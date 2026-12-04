package ro.rentalplatform.savedsearch.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.savedsearch.dto.ChangeFrequencyRequest;
import ro.rentalplatform.savedsearch.dto.CreateSavedSearchRequest;
import ro.rentalplatform.savedsearch.dto.SavedSearchDto;
import ro.rentalplatform.savedsearch.dto.UpdateSavedSearchRequest;
import ro.rentalplatform.savedsearch.service.SavedSearchService;

import java.util.List;

@RestController
@RequestMapping("/api/saved-searches")
@PreAuthorize("hasRole('TENANT')")
public class SavedSearchController {

    private final SavedSearchService savedSearchService;

    public SavedSearchController(SavedSearchService savedSearchService) {
        this.savedSearchService = savedSearchService;
    }

    @GetMapping
    public ResponseEntity<List<SavedSearchDto>> list() {
        return ResponseEntity.ok(savedSearchService.list());
    }

    @PostMapping
    public ResponseEntity<SavedSearchDto> create(@Valid @RequestBody CreateSavedSearchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(savedSearchService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavedSearchDto> update(@PathVariable Long id,
                                                 @Valid @RequestBody UpdateSavedSearchRequest request) {
        return ResponseEntity.ok(savedSearchService.update(id, request));
    }

    @PatchMapping("/{id}/alerts")
    public ResponseEntity<SavedSearchDto> changeFrequency(@PathVariable Long id,
                                                          @Valid @RequestBody ChangeFrequencyRequest request) {
        return ResponseEntity.ok(savedSearchService.changeFrequency(id, request.frequency()));
    }

    @PostMapping("/{id}/seen")
    public ResponseEntity<Void> markSeen(@PathVariable Long id) {
        savedSearchService.markSeen(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        savedSearchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
