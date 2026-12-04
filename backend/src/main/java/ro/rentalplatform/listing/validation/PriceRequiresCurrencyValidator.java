package ro.rentalplatform.listing.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;

public class PriceRequiresCurrencyValidator
        implements ConstraintValidator<PriceRequiresCurrency, ListingSearchCriteria> {

    @Override
    public boolean isValid(ListingSearchCriteria criteria, ConstraintValidatorContext context) {
        if (criteria == null || criteria.currency() != null) {
            return true;
        }
        if (criteria.minPrice() == null && criteria.maxPrice() == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("currency")
                .addConstraintViolation();
        return false;
    }
}
