package ro.rentalplatform.chat.controller;

import jakarta.validation.Valid;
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
import ro.rentalplatform.chat.dto.MessageDto;
import ro.rentalplatform.chat.dto.MessagePageResponse;
import ro.rentalplatform.chat.dto.SendMessageRequest;
import ro.rentalplatform.chat.service.MessageService;

@RestController
@RequestMapping("/api/conversations/{conversationId}")
@PreAuthorize("hasAnyRole('TENANT', 'LANDLORD')")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/messages")
    public ResponseEntity<MessagePageResponse> history(
            @PathVariable Long conversationId,
            @RequestParam(required = false) Long before,
            @RequestParam(defaultValue = "" + MessageService.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(messageService.history(conversationId, before, size));
    }

    @PostMapping("/messages")
    public ResponseEntity<MessageDto> send(@PathVariable Long conversationId,
                                           @Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messageService.send(conversationId, request));
    }

    @PostMapping("/read")
    public ResponseEntity<Void> markRead(@PathVariable Long conversationId) {
        messageService.markRead(conversationId);
        return ResponseEntity.noContent().build();
    }
}
