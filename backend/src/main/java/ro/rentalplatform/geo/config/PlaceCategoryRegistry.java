package ro.rentalplatform.geo.config;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.provider.model.PlaceCategory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Încarcă definițiile categoriilor și etichetele OpenStreetMap din {@code geo/place-categories.json} (GEOD-09).
 */
@Component
public class PlaceCategoryRegistry {

    private static final String CONFIG_PATH = "geo/place-categories.json";

    private final List<CategoryDefinition> definitions;
    private final Map<PlaceCategory, CategoryDefinition> byCategory;
    private final int maxRadiusMeters;

    public PlaceCategoryRegistry() {
        this(loadDefinitions());
    }

    PlaceCategoryRegistry(List<CategoryDefinition> definitions) {
        this.definitions = List.copyOf(definitions);
        Map<PlaceCategory, CategoryDefinition> map = new EnumMap<>(PlaceCategory.class);
        int maxRadius = 0;
        for (CategoryDefinition definition : definitions) {
            if (definition.radiusM() <= 0 || definition.maxCandidates() <= 0) {
                throw new IllegalStateException("Definiție invalidă pentru categoria " + definition.category());
            }
            if (map.put(definition.category(), definition) != null) {
                throw new IllegalStateException("Categorie duplicată în configurație: " + definition.category());
            }
            if (definition.radiusM() > maxRadius) {
                maxRadius = definition.radiusM();
            }
        }
        this.byCategory = Map.copyOf(map);
        this.maxRadiusMeters = maxRadius;
    }

    public List<CategoryDefinition> getAllDefinitions() {
        return definitions;
    }

    public CategoryDefinition getDefinition(PlaceCategory category) {
        CategoryDefinition definition = byCategory.get(category);
        if (definition == null) {
            throw new IllegalArgumentException("Categoria nu este configurată: " + category);
        }
        return definition;
    }

    public int getMaxRadiusMeters() {
        return maxRadiusMeters;
    }

    /** Returnează eticheta în română a primului tag OSM potrivit din categoria cerută. */
    public Optional<String> resolveSubtypeLabel(PlaceCategory category, Map<String, String> osmTags) {
        if (osmTags == null || osmTags.isEmpty()) {
            return Optional.empty();
        }
        CategoryDefinition definition = byCategory.get(category);
        if (definition == null) {
            return Optional.empty();
        }
        for (OsmTagRule rule : definition.tags()) {
            if (rule.matches(osmTags)) {
                return Optional.of(rule.label());
            }
        }
        return Optional.empty();
    }

    /** Potrivește prima categorie și primul subtip din configurație pentru un element OSM. */
    public Optional<CategoryMatch> matchFirstCategory(Map<String, String> osmTags) {
        if (osmTags == null || osmTags.isEmpty()) {
            return Optional.empty();
        }
        for (CategoryDefinition definition : definitions) {
            Optional<String> label = resolveSubtypeLabel(definition.category(), osmTags);
            if (label.isPresent()) {
                return Optional.of(new CategoryMatch(definition.category(), label.get()));
            }
        }
        return Optional.empty();
    }

    private static List<CategoryDefinition> loadDefinitions() {
        JsonMapper mapper = JsonMapper.builder().build();
        ClassPathResource resource = new ClassPathResource(CONFIG_PATH);
        try (InputStream input = resource.getInputStream()) {
            return mapper.readValue(input, new TypeReference<List<CategoryDefinition>>() { });
        } catch (IOException | JacksonException ex) {
            throw new IllegalStateException("Nu am putut citi configurația categoriilor din " + CONFIG_PATH, ex);
        }
    }

    public record OsmTagRule(String key, String value, String label) {

        public boolean matches(Map<String, String> osmTags) {
            return value.equals(osmTags.get(key));
        }
    }

    public record CategoryDefinition(
            PlaceCategory category,
            int radiusM,
            int maxCandidates,
            List<OsmTagRule> tags
    ) {
    }

    public record CategoryMatch(PlaceCategory category, String subtypeLabel) {
    }
}
