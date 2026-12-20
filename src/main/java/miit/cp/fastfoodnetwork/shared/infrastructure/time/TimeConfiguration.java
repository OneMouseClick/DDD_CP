package miit.cp.fastfoodnetwork.shared.infrastructure.time;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfiguration {

    @Bean
    public Clock restaurantClock() {
        return Clock.system(ZoneId.of("Europe/Moscow"));
    }
}
