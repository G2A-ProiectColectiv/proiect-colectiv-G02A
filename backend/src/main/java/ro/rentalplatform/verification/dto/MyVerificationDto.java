package ro.rentalplatform.verification.dto;

import java.util.List;

/** Situația completă a verificărilor proprietarului curent (`GET /api/verifications/me`). */
public record MyVerificationDto(
        VerificationStatusDto identity,
        List<VerificationStatusDto> properties
) {
}
