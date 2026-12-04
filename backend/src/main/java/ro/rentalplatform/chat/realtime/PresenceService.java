package ro.rentalplatform.chat.realtime;

import ro.rentalplatform.chat.realtime.dto.PresenceDto;

import java.util.Collection;
import java.util.List;

public interface PresenceService {

    int MAX_USER_IDS = 50;

    /**
     * Prezența utilizatorilor ceruți, doar pentru cei cu care utilizatorul curent are conversații; ceilalți sunt
     * omiși, ca să nu se poată afla cine este online (CHAT-12). Gol sau peste 50 de id-uri → 400.
     */
    List<PresenceDto> presenceOf(Collection<Long> userIds);
}
