package miit.cp.fastfoodnetwork.analytics.infrastructure.outbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.analytics.application.port.out.EventOutboxPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderOutboxRelay {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderOutboxRelay.class);

    private final EventOutboxPort repository;
    private final OutboxMessageProcessor processor;
    private final int batchSize;

    public OrderOutboxRelay(
            EventOutboxPort repository,
            OutboxMessageProcessor processor,
            @Value("${app.outbox.batch-size:50}") int batchSize) {
        this.repository = repository;
        this.processor = processor;
        this.batchSize = batchSize;
    }

    @Scheduled(
            fixedDelayString = "${app.outbox.poll-interval-ms:1000}",
            initialDelayString = "${app.outbox.initial-delay-ms:2000}")
    public void poll() {
        try {
            List<UUID> ids = repository.findDueIds(batchSize, Instant.now());
            for (UUID id : ids) {
                processor.process(id);
            }
        } catch (RuntimeException exception) {
            LOGGER.warn("Ошибка опроса outbox: {}", exception.getMessage());
        }
    }
}
