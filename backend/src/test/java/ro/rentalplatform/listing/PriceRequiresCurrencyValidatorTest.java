package ro.rentalplatform.listing;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PriceRequiresCurrencyValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private static ListingSearchCriteria criteria(BigDecimal min, BigDecimal max, Currency currency) {
        return new ListingSearchCriteria(min, max, null, null, null, null, null, null, null, null, currency, null);
    }

    @Test
    void priceWithoutCurrencyIsInvalidOnTheCurrencyField() {
        for (ListingSearchCriteria invalid : new ListingSearchCriteria[] {
            criteria(new BigDecimal("100"), null, null),
            criteria(null, new BigDecimal("500"), null),
            criteria(new BigDecimal("100"), new BigDecimal("500"), null)}) {
            Set<ConstraintViolation<ListingSearchCriteria>> violations = validator.validate(invalid);

            assertEquals(1, violations.size());
            assertEquals("currency", violations.iterator().next().getPropertyPath().toString());
        }
    }

    @Test
    void priceWithCurrencyOrNoPriceIsValid() {
        assertTrue(validator.validate(criteria(new BigDecimal("100"), new BigDecimal("500"), Currency.RON)).isEmpty());
        assertTrue(validator.validate(criteria(null, null, Currency.EUR)).isEmpty());
        assertTrue(validator.validate(criteria(null, null, null)).isEmpty());
    }
}
