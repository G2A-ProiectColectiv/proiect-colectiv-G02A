package ro.rentalplatform.savedsearch.mapper;

import org.springframework.stereotype.Component;
import ro.rentalplatform.savedsearch.codec.SavedSearchFilterCodec;
import ro.rentalplatform.savedsearch.domain.SavedSearch;
import ro.rentalplatform.savedsearch.dto.SavedSearchDto;

/** Filtrele ies mereu prin codec, niciodată ca JSON brut din entitate. */
@Component
public class SavedSearchMapper {

    private final SavedSearchFilterCodec filterCodec;

    public SavedSearchMapper(SavedSearchFilterCodec filterCodec) {
        this.filterCodec = filterCodec;
    }

    public SavedSearchDto toDto(SavedSearch search, long newMatches) {
        return new SavedSearchDto(
                search.getId(),
                search.getName(),
                filterCodec.toMap(search.getFilters()),
                search.getSort(),
                search.getFrequency(),
                newMatches,
                search.getLastSeenAt(),
                search.getCreatedAt());
    }
}
