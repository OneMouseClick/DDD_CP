package miit.cp.fastfoodnetwork.shared.domain;

import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDate;

public final class RestaurantDate {

    public static final ZoneId RESTAURANT_ZONE = ZoneId.of("Europe/Moscow");

    private RestaurantDate() {
    }

    public static LocalDate today(Instant instant) {
        if (instant == null) {
            throw new InvalidDataException("Время обязательно для определения даты ресторана");
        }
        return instant.atZone(RESTAURANT_ZONE).toLocalDate();
    }
}
