package ro.rentalplatform.chat.policy;

/** Limita de mesaje pe minut pentru un utilizator, numărată pe toate conversațiile (CHAT-15). */
public interface MessageRateLimiter {

    /** @return {@code false} dacă utilizatorul a depășit limita; altfel consumă o încercare */
    boolean tryAcquire(Long userId);
}
