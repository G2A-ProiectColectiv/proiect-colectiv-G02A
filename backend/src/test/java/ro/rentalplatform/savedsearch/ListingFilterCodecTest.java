package ro.rentalplatform.savedsearch;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.listing.domain.Amenity;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.savedsearch.codec.ListingFilterCodec;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingFilterCodecTest {

    private final ListingFilterCodec codec =
            new ListingFilterCodec(Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void filtersStayIdenticalAfterSavingAndReading() {
        Map<String, Object> filters = Map.of(
                "minPrice", 300, "maxPrice", 500, "currency", "EUR", "type", "APARTMENT",
                "minRooms", 2, "city", "Cluj-Napoca", "amenities", List.of("PARKING", "BALCONY"),
                "availableBy", "2026-12-31");

        ListingSearchCriteria criteria = codec.toCriteria(codec.toJson(filters));

        assertEquals(new BigDecimal("300"), criteria.minPrice());
        assertEquals(new BigDecimal("500"), criteria.maxPrice());
        assertEquals(Currency.EUR, criteria.currency());
        assertEquals(PropertyType.APARTMENT, criteria.type());
        assertEquals((short) 2, criteria.minRooms());
        assertEquals("Cluj-Napoca", criteria.city());
        assertEquals(Set.of(Amenity.PARKING, Amenity.BALCONY), criteria.amenities());
        assertEquals(LocalDate.of(2026, 12, 31), criteria.availableBy());
        assertNull(criteria.createdAfter());
    }

    @Test
    void emptyValuesAreNotStored() {
        String json = codec.toJson(Map.of("city", "Iași"));

        assertEquals(Map.of("city", "Iași"), codec.toMap(json));
    }

    @Test
    void unknownFilterIsRejected() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> codec.toJson(Map.of("color", "red")));

        assertEquals("filters", ex.getFieldErrors().get(0).field());
    }

    @Test
    void internalCreatedAfterFilterCannotBeSaved() {
        assertThrows(BadRequestException.class,
                () -> codec.toJson(Map.of("createdAfter", "2026-01-01T00:00:00Z", "city", "Iași")));
    }

    @Test
    void invalidValuesAreRejected() {
        assertThrows(BadRequestException.class, () -> codec.toJson(Map.of("type", "CASTLE")));
        assertThrows(BadRequestException.class, () -> codec.toJson(Map.of("minRooms", "many")));
        assertThrows(BadRequestException.class, () -> codec.toJson(Map.of("currency", "USD")));
    }

    @Test
    void priceWithoutCurrencyIsRejectedOnTheCurrencyField() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> codec.toJson(Map.of("minPrice", 100)));

        assertEquals("currency", ex.getFieldErrors().get(0).field());
    }

    @Test
    void negativeValuesAreRejectedOnTheirField() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> codec.toJson(Map.of("minRooms", -1)));

        assertFalse(ex.getFieldErrors().isEmpty());
        assertEquals("minRooms", ex.getFieldErrors().get(0).field());
    }
}
