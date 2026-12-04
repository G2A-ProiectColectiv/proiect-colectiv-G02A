package ro.rentalplatform.chat.realtime;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPresenceTrackerTest {

    private final InMemoryPresenceTracker tracker = new InMemoryPresenceTracker();

    @Test
    void userIsOfflineOnlyAfterTheLastSessionCloses() {
        assertTrue(tracker.markOnline(1L, "s1"), "prima sesiune îl face online");
        assertFalse(tracker.markOnline(1L, "s2"), "a doua sesiune nu schimbă nimic");
        assertTrue(tracker.isOnline(1L));

        assertEquals(Optional.empty(), tracker.markOffline("s1"));
        assertTrue(tracker.isOnline(1L));

        assertEquals(Optional.of(1L), tracker.markOffline("s2"));
        assertFalse(tracker.isOnline(1L));
    }

    @Test
    void unknownSessionIsIgnored() {
        assertEquals(Optional.empty(), tracker.markOffline("nope"));
    }

    @Test
    void usersAreIndependent() {
        tracker.markOnline(1L, "s1");
        tracker.markOnline(2L, "s2");

        tracker.markOffline("s1");

        assertFalse(tracker.isOnline(1L));
        assertTrue(tracker.isOnline(2L));
    }
}
