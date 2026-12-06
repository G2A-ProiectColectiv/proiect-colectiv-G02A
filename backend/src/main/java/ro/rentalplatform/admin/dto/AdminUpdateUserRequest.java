package ro.rentalplatform.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminUpdateUserRequest(
        @NotBlank(message = "Prenumele este obligatoriu.")
        @Size(max = 100, message = "Prenumele poate avea maximum 100 de caractere.")
        String firstName,

        @NotBlank(message = "Numele este obligatoriu.")
        @Size(max = 100, message = "Numele poate avea maximum 100 de caractere.")
        String lastName,

        @NotBlank(message = "Adresa de email este obligatorie.")
        @Email(message = "Adresa de email nu este validă.")
        @Size(max = 255, message = "Adresa de email poate avea maximum 255 de caractere.")
        String email,

        @Pattern(
                regexp = "^$|^(07\\d{8}|\\+407\\d{8})$",
                message = "Introdu un număr valid (07XXXXXXXX sau +407XXXXXXXX)."
        )
        String phone,

        @Size(max = 1000, message = "Descrierea poate avea maximum 1000 de caractere.")
        String bio
) {
}
