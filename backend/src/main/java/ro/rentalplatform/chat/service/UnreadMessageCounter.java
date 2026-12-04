package ro.rentalplatform.chat.service;

/** Interfață mică pentru bara de navigare: doar numărul de mesaje necitite, fără acces la mesaje. */
public interface UnreadMessageCounter {

    long countForUser(Long userId);
}
