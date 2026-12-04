package ro.rentalplatform.savedsearch.dto;

import jakarta.validation.constraints.NotNull;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

public record ChangeFrequencyRequest(
        @NotNull(message = "Frecvența este obligatorie.")
        AlertFrequency frequency
) {
}
