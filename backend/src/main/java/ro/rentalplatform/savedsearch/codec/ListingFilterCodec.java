package ro.rentalplatform.savedsearch.codec;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.FieldErrorDto;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JSON ↔ {@link ListingSearchCriteria}. Serializează clasa întreagă, deci un filtru nou adăugat în criterii
 * (de exemplu „doar verificate”, din faza A) se salvează fără modificări aici.
 */
@Component
public class ListingFilterCodec implements SavedSearchFilterCodec {

    private static final String FIELD = "filters";

    /** {@code createdAfter} e folosit intern la numărarea anunțurilor noi și nu face parte din filtrele salvate. */
    private static final String INTERNAL_FILTER = "createdAfter";

    private static final Set<String> KNOWN_FILTERS = Arrays.stream(ListingSearchCriteria.class.getRecordComponents())
            .map(RecordComponent::getName)
            .filter(name -> !INTERNAL_FILTER.equals(name))
            .collect(Collectors.toUnmodifiableSet());

    private final Validator validator;
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(
                    JsonInclude.Include.NON_NULL))
            .build();

    public ListingFilterCodec(Validator validator) {
        this.validator = validator;
    }

    @Override
    public String toJson(Map<String, Object> filters) {
        rejectUnknown(filters);
        ListingSearchCriteria criteria = parse(filters);
        validate(criteria);
        return mapper.writeValueAsString(criteria);
    }

    @Override
    public Map<String, Object> toMap(String json) {
        return mapper.readValue(json, new TypeReference<Map<String, Object>>() { });
    }

    @Override
    public ListingSearchCriteria toCriteria(String json) {
        return mapper.readValue(json, ListingSearchCriteria.class);
    }

    private void rejectUnknown(Map<String, Object> filters) {
        List<String> unknown = filters.keySet().stream()
                .filter(key -> !KNOWN_FILTERS.contains(key))
                .sorted()
                .toList();
        if (!unknown.isEmpty()) {
            throw invalid("Filtre necunoscute: " + String.join(", ", unknown) + ".");
        }
    }

    private ListingSearchCriteria parse(Map<String, Object> filters) {
        try {
            return mapper.convertValue(filters, ListingSearchCriteria.class);
        } catch (JacksonException ex) {
            throw invalid("Filtrele conțin o valoare invalidă.");
        }
    }

    private void validate(ListingSearchCriteria criteria) {
        Set<ConstraintViolation<ListingSearchCriteria>> violations = validator.validate(criteria);
        if (violations.isEmpty()) {
            return;
        }
        List<FieldErrorDto> errors = violations.stream()
                .map(violation -> new FieldErrorDto(violation.getPropertyPath().toString(), violation.getMessage()))
                .sorted(Comparator.comparing(FieldErrorDto::field))
                .toList();
        throw new BadRequestException("Filtrele nu sunt valide.", errors);
    }

    private BadRequestException invalid(String message) {
        return new BadRequestException(message, List.of(new FieldErrorDto(FIELD, message)));
    }
}
