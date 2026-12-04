package ro.rentalplatform.chat.realtime;

public interface TypingService {

    /** Trimite „scrie…” celuilalt participant; semnalele prea dese se ignoră (CHAT-12). */
    void signal(Long conversationId, boolean typing);
}
