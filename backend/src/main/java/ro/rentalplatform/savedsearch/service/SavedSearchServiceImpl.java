package ro.rentalplatform.savedsearch.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.common.security.OwnershipVerifier;
import ro.rentalplatform.common.web.SortParser;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.savedsearch.codec.SavedSearchFilterCodec;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.domain.SavedSearch;
import ro.rentalplatform.savedsearch.dto.CreateSavedSearchRequest;
import ro.rentalplatform.savedsearch.dto.SavedSearchDto;
import ro.rentalplatform.savedsearch.dto.UpdateSavedSearchRequest;
import ro.rentalplatform.savedsearch.mapper.SavedSearchMapper;
import ro.rentalplatform.savedsearch.repository.SavedSearchRepository;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.service.UserService;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class SavedSearchServiceImpl implements SavedSearchService {

    private static final Set<String> SORT_FIELDS = Set.of("price", "createdAt");
    private static final Set<String> CURRENCY_SORT_FIELDS = Set.of("price");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final SavedSearchRepository repository;
    private final SavedSearchFilterCodec filterCodec;
    private final NewMatchesCounter newMatchesCounter;
    private final SavedSearchMapper mapper;
    private final OwnershipVerifier ownershipVerifier;
    private final CurrentUserProvider currentUserProvider;
    private final UserService userService;

    public SavedSearchServiceImpl(SavedSearchRepository repository,
                                  SavedSearchFilterCodec filterCodec,
                                  NewMatchesCounter newMatchesCounter,
                                  SavedSearchMapper mapper,
                                  OwnershipVerifier ownershipVerifier,
                                  CurrentUserProvider currentUserProvider,
                                  UserService userService) {
        this.repository = repository;
        this.filterCodec = filterCodec;
        this.newMatchesCounter = newMatchesCounter;
        this.mapper = mapper;
        this.ownershipVerifier = ownershipVerifier;
        this.currentUserProvider = currentUserProvider;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavedSearchDto> list() {
        Long userId = currentTenantId();
        return repository.findByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(search -> mapper.toDto(search, newMatchesCounter.count(search)))
                .toList();
    }

    @Override
    @Transactional
    public SavedSearchDto create(CreateSavedSearchRequest request) {
        Long userId = currentTenantId();
        if (repository.countByUserId(userId) >= MAX_PER_USER) {
            throw new ConflictException("Poți salva cel mult " + MAX_PER_USER + " căutări.");
        }

        SavedSearch search = new SavedSearch();
        search.setUserId(userId);
        search.setName(request.name().trim());
        applyFilters(search, request.filters(), request.sort());
        search.setFrequency(request.frequency() != null ? request.frequency() : AlertFrequency.OFF);
        search.setLastSeenAt(Instant.now());

        SavedSearch saved = repository.save(search);
        return mapper.toDto(saved, 0);
    }

    @Override
    @Transactional
    public SavedSearchDto update(Long id, UpdateSavedSearchRequest request) {
        SavedSearch search = findOwned(id);

        boolean searchChanged = !Objects.equals(search.getSort(), normalizeSort(request.sort()))
                || filtersChanged(search, request.filters());
        search.setName(request.name().trim());
        applyFilters(search, request.filters(), request.sort());
        if (request.frequency() != null) {
            search.setFrequency(request.frequency());
        }
        if (searchChanged) {
            // Alte filtre înseamnă alte rezultate: „anunțurile noi” se numără de acum încolo.
            search.setLastSeenAt(Instant.now());
        }
        return mapper.toDto(search, newMatchesCounter.count(search));
    }

    @Override
    @Transactional
    public SavedSearchDto changeFrequency(Long id, AlertFrequency frequency) {
        SavedSearch search = findOwned(id);
        search.setFrequency(frequency);
        return mapper.toDto(search, newMatchesCounter.count(search));
    }

    @Override
    @Transactional
    public void markSeen(Long id) {
        findOwned(id).setLastSeenAt(Instant.now());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(findOwned(id));
    }

    private void applyFilters(SavedSearch search, Map<String, Object> filters, String sort) {
        String json = filterCodec.toJson(filters);
        String normalizedSort = normalizeSort(sort);
        if (normalizedSort != null) {
            ListingSearchCriteria criteria = filterCodec.toCriteria(json);
            // Aceleași reguli ca la căutare: sortarea după preț cere moneda (CAUT-18).
            SortParser.parse(normalizedSort, SORT_FIELDS, DEFAULT_SORT, CURRENCY_SORT_FIELDS,
                    criteria.currency() != null);
        }
        search.setFilters(json);
        search.setSort(normalizedSort);
    }

    private boolean filtersChanged(SavedSearch search, Map<String, Object> newFilters) {
        return !Objects.equals(search.getFilters() == null ? null : filterCodec.toMap(search.getFilters()),
                filterCodec.toMap(filterCodec.toJson(newFilters)));
    }

    private String normalizeSort(String sort) {
        return sort == null || sort.isBlank() ? null : sort.trim();
    }

    private SavedSearch findOwned(Long id) {
        SavedSearch search = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Căutarea salvată nu a fost găsită."));
        ownershipVerifier.verify(search, currentTenantId());
        return search;
    }

    private Long currentTenantId() {
        Long userId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
        if (!Role.TENANT.name().equals(userService.getById(userId).role())) {
            throw new ForbiddenOperationException("Căutările salvate sunt disponibile doar chiriașilor.");
        }
        return userId;
    }
}
