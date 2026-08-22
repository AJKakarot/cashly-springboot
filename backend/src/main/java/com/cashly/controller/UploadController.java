package com.cashly.controller;

import com.cashly.dto.response.UploadResponse;
import com.cashly.exception.BadRequestException;
import com.cashly.security.SecurityUtils;
import com.cashly.service.UploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping
    public UploadResponse upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("No file provided");
        }
        String url = uploadService.uploadReceipt(file, SecurityUtils.currentUserId());
        return UploadResponse.builder().url(url).build();
    }
}
