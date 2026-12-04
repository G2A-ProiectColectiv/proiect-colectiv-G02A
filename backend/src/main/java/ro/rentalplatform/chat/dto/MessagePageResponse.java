package ro.rentalplatform.chat.dto;

import java.util.List;

/** Istoric cu cursor: {@code nextCursor} este {@code null} când nu mai există mesaje mai vechi. */
public record MessagePageResponse(List<MessageDto> messages, Long nextCursor) {
}
