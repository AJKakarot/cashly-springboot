package com.cashly.service;

import com.cashly.config.CloudinaryProperties;
import com.cashly.exception.BadRequestException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class UploadService {

    private final CloudinaryProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public UploadService(CloudinaryProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    public String uploadReceipt(MultipartFile file, UUID userId) {
        if (properties.cloudName() == null || properties.cloudName().isBlank()) {
            throw new BadRequestException("Cloudinary is not configured");
        }
        try {
            long timestamp = Instant.now().getEpochSecond();
            String publicId = userId + "_" + timestamp;
            String folder = properties.folder();
            String toSign = "folder=" + folder + "&public_id=" + publicId + "&timestamp=" + timestamp + properties.apiSecret();
            String signature = sha1(toSign);

            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename() != null ? file.getOriginalFilename() : "receipt.jpg";
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);
            body.add("api_key", properties.apiKey());
            body.add("timestamp", String.valueOf(timestamp));
            body.add("signature", signature);
            body.add("folder", folder);
            body.add("public_id", publicId);

            String response = restClient.post()
                    .uri("https://api.cloudinary.com/v1_1/" + properties.cloudName() + "/image/upload")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            String url = json.path("secure_url").asText(null);
            if (url == null) {
                throw new BadRequestException("Upload failed");
            }
            return url;
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Upload failed: " + ex.getMessage());
        }
    }

    private String sha1(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}
