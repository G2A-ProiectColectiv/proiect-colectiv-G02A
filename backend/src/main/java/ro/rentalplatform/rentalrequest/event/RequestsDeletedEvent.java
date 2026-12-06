package ro.rentalplatform.rentalrequest.event;

import java.util.List;

/** Publicat când una sau mai multe cereri de închiriere sunt șterse logic. */
public record RequestsDeletedEvent(
        List<Long> requestIds
) {
}
