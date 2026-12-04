package ro.rentalplatform.chat.domain;

/** De ce o conversație nu mai acceptă mesaje, așa cum o vede utilizatorul curent. */
public enum ReadOnlyReason {
    BLOCKED_BY_ME,
    USER_DELETED,
    TARGET_INACTIVE
}
