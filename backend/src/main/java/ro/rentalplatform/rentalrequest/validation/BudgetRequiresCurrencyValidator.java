package ro.rentalplatform.rentalrequest.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ro.rentalplatform.rentalrequest.dto.RentalRequestSearchCriteria;

public class BudgetRequiresCurrencyValidator
        implements ConstraintValidator<BudgetRequiresCurrency, RentalRequestSearchCriteria> {

    @Override
    public boolean isValid(RentalRequestSearchCriteria criteria, ConstraintValidatorContext context) {
        if (criteria == null || criteria.currency() != null) {
            return true;
        }
        if (criteria.minBudget() == null && criteria.maxBudget() == null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("currency")
                .addConstraintViolation();
        return false;
    }
}
