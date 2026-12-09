package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.FieldErrorDto;
import ro.rentalplatform.listing.service.ListingVerificationService;

import java.util.List;
import java.util.Locale;

/** Verifică unicitatea numărului cadastral printre anunțurile verificate (VER-08). */
@Component
public class CadastralNumberGuard {

    private final ListingVerificationService listingVerificationService;

    public CadastralNumberGuard(ListingVerificationService listingVerificationService) {
        this.listingVerificationService = listingVerificationService;
    }

    public String validateAndNormalize(String rawCadastral, Long listingId) {
        if (rawCadastral == null || rawCadastral.isBlank()) {
            throw new BadRequestException(
                    "Numărul cadastral este obligatoriu pentru verificarea proprietății.",
                    List.of(new FieldErrorDto("cadastralNumber", "Numărul cadastral este obligatoriu."))
            );
        }
        String normalized = rawCadastral.trim().replaceAll("\\s+", " ");
        String lookupKey = normalized.toLowerCase(Locale.ROOT);
        if (listingVerificationService.existsVerifiedCadastralOnOtherListing(lookupKey, listingId)) {
            throw new ConflictException(
                    "Acest număr cadastral este deja asociat unui alt anunț verificat."
            );
        }
        return normalized;
    }
}
