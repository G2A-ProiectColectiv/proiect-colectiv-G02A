package ro.rentalplatform.user.event;

/** Emis la schimbarea numelui unui utilizator, pentru reevaluarea verificării identității (VER-13). */
public record UserNameChangedEvent(
        Long userId,
        String oldFullName,
        String newFullName
) {
}
