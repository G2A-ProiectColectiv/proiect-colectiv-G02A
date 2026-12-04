package ro.rentalplatform.chat.realtime;

import java.util.Optional;

/** Cine este online. Un utilizator poate avea mai multe sesiuni (taburi, dispozitive). */
public interface PresenceTracker {

    /** @return {@code true} dacă este prima sesiune a utilizatorului (tocmai a devenit online) */
    boolean markOnline(Long userId, String sessionId);

    /** @return id-ul utilizatorului dacă sesiunea închisă a fost ultima a lui (tocmai a devenit offline) */
    Optional<Long> markOffline(String sessionId);

    boolean isOnline(Long userId);
}
