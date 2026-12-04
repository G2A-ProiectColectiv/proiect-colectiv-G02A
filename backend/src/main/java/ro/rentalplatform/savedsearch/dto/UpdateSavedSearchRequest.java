package ro.rentalplatform.savedsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

import java.util.Map;

/** Aceleași câmpuri ca la creare; o {@code frequency} lipsă păstrează frecvența de până acum. */
public record UpdateSavedSearchRequest(
        @NotBlank(message = "Numele este obligatoriu.")
        @Size(max = 100, message = "Numele poate avea cel mult 100 de caractere.")
        String name,

        @NotNull(message = "Filtrele sunt obligatorii.")
        Map<String, Object> filters,

        String sort,

        AlertFrequency frequency
) {
}
