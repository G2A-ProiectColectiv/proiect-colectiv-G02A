package ro.rentalplatform.chat.target;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.domain.ConversationTargetType;

import java.util.List;

/** Alege resolverul potrivit tipului de țintă; un tip nou înseamnă doar un nou resolver. */
@Component
public class ConversationTargetResolvers {

    private final List<ConversationTargetResolver> resolvers;

    public ConversationTargetResolvers(List<ConversationTargetResolver> resolvers) {
        this.resolvers = resolvers;
    }

    public ConversationTargetResolver forType(ConversationTargetType type) {
        return resolvers.stream()
                .filter(resolver -> resolver.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Nu există resolver pentru " + type));
    }
}
