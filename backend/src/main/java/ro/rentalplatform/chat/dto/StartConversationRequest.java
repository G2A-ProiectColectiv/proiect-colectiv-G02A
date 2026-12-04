package ro.rentalplatform.chat.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;

/** Exact unul dintre {@code listingId} și {@code requestId}. */
public record StartConversationRequest(Long listingId, Long requestId) {

    @JsonIgnore
    @AssertTrue(message = "Trimite exact unul dintre listingId și requestId.")
    public boolean isExactlyOneTarget() {
        return (listingId == null) != (requestId == null);
    }
}
