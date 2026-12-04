package ro.rentalplatform.chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.rentalplatform.chat.dto.UnreadCountDto;
import ro.rentalplatform.chat.realtime.PresenceService;
import ro.rentalplatform.chat.realtime.dto.PresenceDto;
import ro.rentalplatform.chat.service.UnreadMessageCounter;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.security.CurrentUserProvider;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@PreAuthorize("hasAnyRole('TENANT', 'LANDLORD')")
public class ChatUnreadController {

    private final UnreadMessageCounter unreadMessageCounter;
    private final PresenceService presenceService;
    private final CurrentUserProvider currentUserProvider;

    public ChatUnreadController(UnreadMessageCounter unreadMessageCounter,
                                PresenceService presenceService,
                                CurrentUserProvider currentUserProvider) {
        this.unreadMessageCounter = unreadMessageCounter;
        this.presenceService = presenceService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadCountDto> unreadCount() {
        Long userId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
        return ResponseEntity.ok(new UnreadCountDto(unreadMessageCounter.countForUser(userId)));
    }

    @GetMapping("/presence")
    public ResponseEntity<List<PresenceDto>> presence(@RequestParam(required = false) List<Long> userIds) {
        return ResponseEntity.ok(presenceService.presenceOf(userIds));
    }
}
