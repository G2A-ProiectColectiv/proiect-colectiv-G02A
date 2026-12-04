package ro.rentalplatform.listing.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * {@code minPrice} sau {@code maxPrice} fără {@code currency} sunt invalide (CAUT-17): nu există curs de schimb,
 * deci un preț nu are sens fără monedă. Eroarea se atașează câmpului {@code currency}.
 */
@Documented
@Constraint(validatedBy = PriceRequiresCurrencyValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PriceRequiresCurrency {

    String message() default "Alege moneda când filtrezi după preț.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
