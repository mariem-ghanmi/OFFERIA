package com.offeria.dto.auth;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** DTO d'authentification et de compte (aucun champ sensible : jamais de hash, secret ou jeton stocké). */
public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 190) String email,
            @NotBlank @Size(min = 10, max = 100) String password,
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,
            @Size(max = 30) String phone,
            @AssertTrue(message = "Vous devez accepter les conditions d'utilisation.") boolean acceptTerms,
            boolean marketingConsent) {}

    public record LoginRequest(@NotBlank @Size(max = 190) String email, @NotBlank @Size(max = 100) String password,
                               @Size(max = 10) String totpCode, @Size(max = 20) String recoveryCode) {}

    public record TokenRequest(@NotBlank @Size(max = 200) String token) {}
    public record EmailRequest(@NotBlank @Email @Size(max = 190) String email) {}
    public record ResetPasswordRequest(@NotBlank @Size(max = 200) String token, @NotBlank @Size(min = 10, max = 100) String newPassword) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 10, max = 100) String newPassword) {}

    public record UserDto(Long id, String email, String firstName, String lastName, String phone, List<String> roles,
                          String status, boolean emailVerified, boolean phoneVerified, boolean professionalVerified,
                          boolean twoFactorEnabled, Long professionalProfileId, String professionalSlug,
                          String loyaltyLevel, Integer loyaltyBalance, String locale, Long avatarFileId) {}

    public record AuthResponse(String accessToken, int expiresIn, UserDto user, boolean twoFactorRequired) {}

    public record MessageResponse(String message) {}

    public record UpdateMeRequest(@NotBlank @Size(max = 80) String firstName, @NotBlank @Size(max = 80) String lastName,
                                  @Size(max = 30) String phone, @Size(max = 5000) String bio, @Size(max = 255) String address,
                                  Long governorateId, Long cityId, LocalDate birthDate, Boolean showPhone, Boolean showEmail,
                                  @Pattern(regexp = "PUBLIC|REGISTERED|PRIVATE") String profileVisibility,
                                  @Pattern(regexp = "fr|ar|en") String locale, Long avatarFileId) {}

    public record MeProfileDto(Long userId, String bio, String address, Long governorateId, Long cityId, LocalDate birthDate,
                               boolean showPhone, boolean showEmail, String profileVisibility, String locale, Long avatarFileId) {}

    public record SessionDto(Long id, String userAgent, String ipAddress, LocalDateTime createdAt, LocalDateTime lastActiveAt,
                             LocalDateTime expiresAt, boolean current) {}

    public record SecurityEventDto(Long id, String type, String severity, String detail, String ipAddress, String userAgent,
                                   LocalDateTime createdAt) {}

    public record TwoFactorSetupResponse(String secret, String otpauthUri, String qrPngBase64) {}
    public record CodeRequest(@NotBlank @Size(max = 10) String code) {}
    public record PasswordAndCodeRequest(@NotBlank String password, @NotBlank @Size(max = 20) String code) {}
    public record RecoveryCodesResponse(List<String> codes, String warning) {}

    public record PublicUser(Long id, String displayName, Long avatarFileId, boolean verified, Long professionalProfileId,
                             String professionalSlug, String phone, String email) {}
}
