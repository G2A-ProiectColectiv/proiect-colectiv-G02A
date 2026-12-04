package ro.rentalplatform.savedsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

import java.util.Map;

/**
 * @param filters   exact filtrele din {@code GET /api/listings}; un filtru necunoscut sau invalid dă 400
 * @param sort      {@code price,asc|desc} sau {@code createdAt,asc|desc}; opțional
 * @param frequency opțional, implicit {@code OFF}
 */
public record CreateSavedSearchRequest(
        @NotBlank(message = "Numele este obligatoriu.")
        @Size(max = 100, message = "Numele poate avea cel mult 100 de caractere.")
        String name,

        @NotNull(message = "Filtrele sunt obligatorii.")
        Map<String, Object> filters,

        String sort,

        AlertFrequency frequency
) {
}
