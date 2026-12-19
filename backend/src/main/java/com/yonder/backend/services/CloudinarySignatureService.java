package com.yonder.backend.services;

import com.yonder.backend.dto.CloudinaryUploadSignatureResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Class name: CloudinarySignatureService
 * Date: 12/05/2026
 * Programmer: Christian Bartle
 * Description: Creates signed upload details for a user's avatar so the
 * client can upload an allowed image directly to Cloudinary.
 *
 * Functions:
 * - createAvatarUploadSignature(Long): Takes a user ID and returns a
 *   CloudinaryUploadSignatureResponse containing the Cloudinary account
 *   details, upload parameters, timestamp, and signature. Throws a
 *   ResponseStatusException with SERVICE_UNAVAILABLE if Cloudinary
 *   configuration is missing.
 * - sha1Hex(String): Takes the canonical string of upload parameters plus
 *   the API secret and returns its SHA-1 digest as a hexadecimal string.
 *
 * Data structures: Uses a TreeMap to keep upload parameters sorted for
 *      signing, a UUID for a unique public ID, an epoch-second timestamp, and
 *      CloudinaryUploadSignatureResponse to return the upload details.
 *
 * Algorithm: Builds the upload parameters, sorts them by key, joins them
 * as key-value pairs, appends the Cloudinary API secret, and computes a
 * SHA-1 hexadecimal signature as required by Cloudinary's signed-upload
 * format. The response restricts formats to JPG, PNG, and WebP and disables
 * overwriting.
 */
@Service
public class CloudinarySignatureService {
    private static final String ALLOWED_FORMATS = "jpg,png,webp";

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;

    public CloudinarySignatureService(
        @Value("${cloudinary.cloud-name:}") String cloudName,
        @Value("${cloudinary.api-key:}") String apiKey,
        @Value("${cloudinary.api-secret:}") String apiSecret
    ) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    public CloudinaryUploadSignatureResponse createAvatarUploadSignature(Long userId) {
        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Cloudinary uploads are not configured on the backend."
            );
        }

        long timestamp = Instant.now().getEpochSecond();
        String folder = "yonder/avatars/user-" + userId;
        String publicId = UUID.randomUUID().toString();
        Map<String, String> parameters = new TreeMap<>();
        parameters.put("allowed_formats", ALLOWED_FORMATS);
        parameters.put("folder", folder);
        parameters.put("overwrite", "false");
        parameters.put("public_id", publicId);
        parameters.put("timestamp", Long.toString(timestamp));

        String parametersToSign = parameters.entrySet().stream()
            .map(entry -> entry.getKey() + "=" + entry.getValue())
            .collect(Collectors.joining("&"));
        String signature = sha1Hex(parametersToSign + apiSecret);

        return new CloudinaryUploadSignatureResponse(
            cloudName,
            apiKey,
            timestamp,
            signature,
            folder,
            publicId,
            ALLOWED_FORMATS,
            false
        );
    }

    private String sha1Hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1")
                .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-1 is unavailable.", exception);
        }
    }
}
