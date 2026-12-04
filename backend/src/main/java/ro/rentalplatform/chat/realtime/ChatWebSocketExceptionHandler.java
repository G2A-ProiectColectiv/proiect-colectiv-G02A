package ro.rentalplatform.chat.realtime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import ro.rentalplatform.common.exception.ApiError;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.location.exception.TooManyRequestsException;

/** Un cadru refuzat primește {@link ApiError} pe {@code /user/queue/errors}, nu rămâne fără răspuns. */
@Slf4j
@ControllerAdvice(assignableTypes = ChatWebSocketController.class)
public class ChatWebSocketExceptionHandler {

    @MessageExceptionHandler
    @SendToUser(destinations = "/queue/errors", broadcast = false)
    public ApiError handle(Exception ex,
                           @Header(SimpMessageHeaderAccessor.DESTINATION_HEADER) String destination) {
        if (ex instanceof BadRequestException bad) {
            return ApiError.of(HttpStatus.BAD_REQUEST.value(), bad.getMessage(), destination,
                    bad.getFieldErrors().isEmpty() ? null : bad.getFieldErrors());
        }
        if (ex instanceof NotFoundException) {
            return ApiError.of(HttpStatus.NOT_FOUND.value(), ex.getMessage(), destination);
        }
        if (ex instanceof ConflictException) {
            return ApiError.of(HttpStatus.CONFLICT.value(), ex.getMessage(), destination);
        }
        if (ex instanceof TooManyRequestsException) {
            return ApiError.of(HttpStatus.TOO_MANY_REQUESTS.value(), ex.getMessage(), destination);
        }
        if (ex instanceof ForbiddenOperationException) {
            return ApiError.of(HttpStatus.FORBIDDEN.value(), ex.getMessage(), destination);
        }
        log.error("Eroare neașteptată la {}", destination, ex);
        return ApiError.of(HttpStatus.INTERNAL_SERVER_ERROR.value(), "A apărut o eroare internă.", destination);
    }
}
