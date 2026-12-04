package ro.rentalplatform.savedsearch.codec;

import ro.rentalplatform.listing.dto.ListingSearchCriteria;

import java.util.Map;

/**
 * Singurul loc care știe cum arată filtrele salvate. Un alt tip de căutare salvată (de exemplu pentru cereri)
 * înseamnă o altă implementare, fără să se modifice serviciul.
 */
public interface SavedSearchFilterCodec {

    /**
     * Validează filtrele trimise de client cu aceleași reguli ca la căutare și întoarce JSON-ul de salvat.
     * Un filtru necunoscut sau invalid dă 400.
     */
    String toJson(Map<String, Object> filters);

    /** Filtrele salvate, așa cum se trimit clientului. */
    Map<String, Object> toMap(String json);

    /** Filtrele salvate ca [criterii de căutare]; JSON-ul salvat anterior trebuie să fie încă valid. */
    ListingSearchCriteria toCriteria(String json);
}
