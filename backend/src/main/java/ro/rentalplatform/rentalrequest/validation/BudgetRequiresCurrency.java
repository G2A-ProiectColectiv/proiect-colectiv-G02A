package ro.rentalplatform.rentalrequest.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** {@code minBudget} sau {@code maxBudget} fără {@code currency} sunt invalide (CAUT-17); eroarea ține de {@code currency}. */
@Documented
@Constraint(validatedBy = BudgetRequiresCurrencyValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface BudgetRequiresCurrency {

    String message() default "Alege moneda când filtrezi după buget.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
