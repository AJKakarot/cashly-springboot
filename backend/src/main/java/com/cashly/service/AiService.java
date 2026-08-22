package com.cashly.service;

import com.cashly.config.GroqProperties;
import com.cashly.dto.response.InsightResponse;
import com.cashly.dto.response.ParsedItemResponse;
import com.cashly.exception.BadRequestException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class AiService {

    private static final String GROQ_BASE = "https://api.groq.com/openai/v1";

    private final GroqProperties groqProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public AiService(GroqProperties groqProperties, ObjectMapper objectMapper) {
        this.groqProperties = groqProperties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    public List<ParsedItemResponse> parseText(String text, String optionalApiKey) {
        String apiKey = resolveApiKey(optionalApiKey);
        String prompt = "Parse the following text and extract ALL transactions: \"" + text + "\"";
        JsonNode result = chat(apiKey, systemInstruction(), prompt, 0.1);
        return mapParsedItems(result);
    }

    public List<ParsedItemResponse> parseAudio(String base64Audio, String mimeType, String optionalApiKey) {
        String apiKey = resolveApiKey(optionalApiKey);
        byte[] audioBytes;
        try {
            audioBytes = Base64.getDecoder().decode(base64Audio);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid audio data");
        }
        if (audioBytes.length == 0) {
            throw new BadRequestException("Empty audio recording — speak for at least 1 second");
        }
        String transcript = transcribe(apiKey, audioBytes, mimeType);
        if (transcript.isBlank()) {
            throw new BadRequestException("Could not transcribe audio");
        }
        String prompt = "Parse the following text and extract ALL transactions: \"" + transcript + "\"";
        JsonNode result = chat(apiKey, systemInstruction(), prompt, 0.1);
        return mapParsedItems(result);
    }

    public List<InsightResponse> generateInsights(String summary, String optionalApiKey) {
        String apiKey = resolveApiKey(optionalApiKey);
        if (apiKey.isBlank()) {
            return List.of();
        }
        try {
            JsonNode result = chat(apiKey, insightsPrompt(), summary, 0.7);
            if (result.isArray()) {
                return objectMapper.convertValue(result, new TypeReference<List<InsightResponse>>() {});
            }
            JsonNode insights = result.get("insights");
            if (insights != null && insights.isArray()) {
                return objectMapper.convertValue(insights, new TypeReference<List<InsightResponse>>() {});
            }
            return List.of();
        } catch (Exception ex) {
            return List.of();
        }
    }

    private String resolveApiKey(String optionalApiKey) {
        if (optionalApiKey != null && !optionalApiKey.isBlank()) {
            return optionalApiKey;
        }
        String envKey = groqProperties.apiKey();
        if (envKey == null || envKey.isBlank()) {
            throw new BadRequestException("API key not configured. Set GROQ_API_KEY or pass apiKey.");
        }
        return envKey;
    }

    private JsonNode chat(String apiKey, String systemPrompt, String userMessage, double temperature) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", groqProperties.chatModel());
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));
        body.put("response_format", Map.of("type", "json_object"));
        body.put("temperature", temperature);

        try {
            String response = restClient.post()
                    .uri(GROQ_BASE + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").path(0).path("message").path("content").asText("{}");
            return objectMapper.readTree(content);
        } catch (RestClientResponseException ex) {
            throw new BadRequestException("Groq API error: " + extractGroqError(ex.getResponseBodyAsString()));
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Groq API request failed");
        }
    }

    private String transcribe(String apiKey, byte[] audioBytes, String mimeType) {
        String resolvedMime = (mimeType == null || mimeType.isBlank()) ? "audio/webm" : mimeType.split(";")[0].trim();
        String filename = filenameForMime(resolvedMime);
        String boundary = "CashlyBoundary" + UUID.randomUUID();
        byte[] body = buildMultipartBody(boundary, audioBytes, filename, resolvedMime, groqProperties.whisperModel());

        try {
            String response = restClient.post()
                    .uri(GROQ_BASE + "/audio/transcriptions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.parseMediaType("multipart/form-data; boundary=" + boundary))
                    .body(body)
                    .retrieve()
                    .body(String.class);

            return objectMapper.readTree(response).path("text").asText("");
        } catch (RestClientResponseException ex) {
            throw new BadRequestException("Groq transcription failed: " + extractGroqError(ex.getResponseBodyAsString()));
        } catch (Exception ex) {
            throw new BadRequestException("Groq transcription failed");
        }
    }

    private static byte[] buildMultipartBody(
            String boundary,
            byte[] fileBytes,
            String filename,
            String mimeType,
            String model
    ) {
        try {
            String lineEnd = "\r\n";
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            out.write(("--" + boundary + lineEnd).getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"" + lineEnd)
                    .getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Type: " + mimeType + lineEnd + lineEnd).getBytes(StandardCharsets.UTF_8));
            out.write(fileBytes);
            out.write(lineEnd.getBytes(StandardCharsets.UTF_8));

            out.write(("--" + boundary + lineEnd).getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Disposition: form-data; name=\"model\"" + lineEnd + lineEnd).getBytes(StandardCharsets.UTF_8));
            out.write((model + lineEnd).getBytes(StandardCharsets.UTF_8));

            out.write(("--" + boundary + "--" + lineEnd).getBytes(StandardCharsets.UTF_8));
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to build multipart request", ex);
        }
    }

    private static String filenameForMime(String mimeType) {
        return switch (mimeType) {
            case "audio/mp4", "audio/m4a" -> "recording.m4a";
            case "audio/mpeg", "audio/mp3" -> "recording.mp3";
            case "audio/wav" -> "recording.wav";
            case "audio/ogg" -> "recording.ogg";
            default -> "recording.webm";
        };
    }

    private String extractGroqError(String body) {
        if (body == null || body.isBlank()) {
            return "unknown error";
        }
        try {
            JsonNode error = objectMapper.readTree(body).path("error");
            String message = error.path("message").asText("");
            return message.isBlank() ? body : message;
        } catch (Exception ex) {
            return body.length() > 200 ? body.substring(0, 200) : body;
        }
    }

    private List<ParsedItemResponse> mapParsedItems(JsonNode result) {
        JsonNode transactions = result.has("transactions") ? result.get("transactions") : result;
        if (!transactions.isArray()) {
            transactions = objectMapper.createArrayNode().add(transactions);
        }

        List<ParsedItemResponse> items = new ArrayList<>();
        for (JsonNode node : transactions) {
            items.add(ParsedItemResponse.builder()
                    .recordType(node.path("recordType").asText(null))
                    .amount(node.hasNonNull("amount") ? node.get("amount").decimalValue() : null)
                    .currency(node.path("currency").asText("INR"))
                    .type(node.path("type").asText(null))
                    .category(node.path("category").asText(null))
                    .description(node.path("description").asText(""))
                    .person(node.path("person").asText(null))
                    .date(node.path("date").asText(null))
                    .build());
        }
        return items;
    }

    private String systemInstruction() {
        String today = LocalDate.now().toString();
        return """
                You are a smart financial assistant that parses messy, informal, spoken, or shorthand financial inputs into structured data. Users may write/speak in English, Hindi, Hinglish, or any mix.

                Rules:
                1. Determine if it's a transaction or debt (lending/borrowing involving a person's name).
                2. For transactions: recordType=transaction, type=Income|Expense|Transfer, category from Food, Travel, Entertainment, Bills, EMI, Shopping, Salary, Other.
                3. For debts: recordType=debt, type=Lent|Borrowed, extract person name.
                4. Parse k as thousand (2k=2000).
                5. Default currency INR.
                6. Relative dates to YYYY-MM-DD. Today is %s.
                7. Parse ALL transactions in one input.

                Respond ONLY with JSON: { "transactions": [ { recordType, amount, currency, type, category, description, person, date? } ] }
                """.formatted(today);
    }

    private String insightsPrompt() {
        return """
                You are a personal finance advisor. Analyze the user's financial data and provide 3 short, actionable insights with numbers.
                Respond ONLY with JSON array: [{ "emoji": "📊", "title": "short title", "body": "1-2 sentence insight" }]
                """;
    }
}
