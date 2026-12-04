package ro.rentalplatform.chat.realtime;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import ro.rentalplatform.chat.dto.SendMessageRequest;
import ro.rentalplatform.chat.realtime.dto.ReadFrame;
import ro.rentalplatform.chat.realtime.dto.SendFrame;
import ro.rentalplatform.chat.realtime.dto.TypingFrame;
import ro.rentalplatform.chat.service.MessageService;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.FieldErrorDto;

import java.util.List;
import java.util.Set;

/** Primește cadrele STOMP și le dă mai departe serviciilor; regulile sunt aceleași ca la REST. */
@Controller
public class ChatWebSocketController {

    private final MessageService messageService;
    private final TypingService typingService;
    private final Validator validator;

    public ChatWebSocketController(MessageService messageService, TypingService typingService, Validator validator) {
        this.messageService = messageService;
        this.typingService = typingService;
        this.validator = validator;
    }

    @MessageMapping("/chat.send")
    public void send(SendFrame frame) {
        validate(frame);
        messageService.send(frame.conversationId(), new SendMessageRequest(frame.body()));
    }

    @MessageMapping("/chat.typing")
    public void typing(TypingFrame frame) {
        validate(frame);
        typingService.signal(frame.conversationId(), frame.typing());
    }

    @MessageMapping("/chat.read")
    public void read(ReadFrame frame) {
        validate(frame);
        messageService.markRead(frame.conversationId());
    }

    private <T> void validate(T frame) {
        if (frame == null) {
            throw new BadRequestException("Cadrul trimis este gol.");
        }
        Set<ConstraintViolation<T>> violations = validator.validate(frame);
        if (!violations.isEmpty()) {
            List<FieldErrorDto> errors = violations.stream()
                    .map(v -> new FieldErrorDto(v.getPropertyPath().toString(), v.getMessage()))
                    .toList();
            throw new BadRequestException("Datele trimise nu sunt valide.", errors);
        }
    }
}
