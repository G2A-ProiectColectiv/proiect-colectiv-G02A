package ro.rentalplatform.chat.realtime;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Prezența în memoria aplicației: merge doar cu o singură instanță. Pentru mai multe instanțe se înlocuiește
 * cu o implementare pe bază comună, prin interfața {@link PresenceTracker}.
 */
@Component
public class InMemoryPresenceTracker implements PresenceTracker {

    private final Map<Long, Set<String>> sessionsByUser = new ConcurrentHashMap<>();
    private final Map<String, Long> userBySession = new ConcurrentHashMap<>();

    @Override
    public boolean markOnline(Long userId, String sessionId) {
        userBySession.put(sessionId, userId);
        AtomicBoolean first = new AtomicBoolean(false);
        sessionsByUser.compute(userId, (id, sessions) -> {
            Set<String> updated = sessions == null ? new HashSet<>() : new HashSet<>(sessions);
            first.set(updated.isEmpty());
            updated.add(sessionId);
            return updated;
        });
        return first.get();
    }

    @Override
    public Optional<Long> markOffline(String sessionId) {
        Long userId = userBySession.remove(sessionId);
        if (userId == null) {
            return Optional.empty();
        }
        AtomicReference<Long> wentOffline = new AtomicReference<>();
        sessionsByUser.compute(userId, (id, sessions) -> {
            if (sessions == null) {
                return null;
            }
            Set<String> updated = new HashSet<>(sessions);
            updated.remove(sessionId);
            if (updated.isEmpty()) {
                wentOffline.set(userId);
                return null;
            }
            return updated;
        });
        return Optional.ofNullable(wentOffline.get());
    }

    @Override
    public boolean isOnline(Long userId) {
        return sessionsByUser.containsKey(userId);
    }
}
