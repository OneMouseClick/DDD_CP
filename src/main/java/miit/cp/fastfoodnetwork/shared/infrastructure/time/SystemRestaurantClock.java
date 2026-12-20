package miit.cp.fastfoodnetwork.shared.infrastructure.time;

import java.time.Clock;
import java.time.Instant;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import org.springframework.stereotype.Component;

@Component
public class SystemRestaurantClock implements RestaurantClock {

    private final Clock clock;

    public SystemRestaurantClock(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Instant now() {
        return clock.instant();
    }
}
