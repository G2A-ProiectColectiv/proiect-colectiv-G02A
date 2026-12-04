package ro.rentalplatform.chat.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.chat.dto.ConversationDto;
import ro.rentalplatform.chat.dto.ConversationSummaryDto;
import ro.rentalplatform.chat.dto.StartConversationRequest;
import ro.rentalplatform.chat.service.ConversationService;
import ro.rentalplatform.common.dto.PageResponse;

@RestController
@RequestMapping("/api/conversations")
@PreAuthorize("hasAnyRole('TENANT', 'LANDLORD')")
public class ConversationController {

    private static final int MAX_PAGE_SIZE = 50;

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public ResponseEntity<ConversationDto> start(@Valid @RequestBody StartConversationRequest request) {
        ConversationService.StartResult result = conversationService.start(request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.conversation());
    }

    @GetMapping
    public ResponseEntity<PageResponse<ConversationSummaryDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), MAX_PAGE_SIZE));
        return ResponseEntity.ok(conversationService.list(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConversationDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(conversationService.get(id));
    }

    @PostMapping("/{id}/hide")
    public ResponseEntity<Void> hide(@PathVariable Long id) {
        conversationService.hide(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<Void> block(@PathVariable Long id) {
        conversationService.block(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<Void> unblock(@PathVariable Long id) {
        conversationService.unblock(id);
        return ResponseEntity.noContent().build();
    }
}
