package com.yonder.backend.dto;

public record CloudinaryUploadSignatureResponse(
    String cloudName,
    String apiKey,
    long timestamp,
    String signature,
    String folder,
    String publicId,
    String allowedFormats,
    boolean overwrite
) {
}
