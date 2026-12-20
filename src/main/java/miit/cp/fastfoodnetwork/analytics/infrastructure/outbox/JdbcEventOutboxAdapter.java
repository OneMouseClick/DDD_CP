package miit.cp.fastfoodnetwork.analytics.infrastructure.outbox;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.analytics.application.port.out.EventOutboxPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcEventOutboxAdapter implements EventOutboxPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcEventOutboxAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<UUID> findDueIds(int limit, Instant now) {
        String sql = """
                SELECT id
                FROM orders_outbox
                WHERE processed_at IS NULL AND next_attempt_at <= ?
                ORDER BY next_attempt_at, created_at
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getObject("id", UUID.class),
                Timestamp.from(now), limit);
    }

    @Override
    public Optional<OutboxEvent> lockById(UUID id) {
        String sql = """
                SELECT id, order_id, total_amount, occurred_at, attempts
                FROM orders_outbox
                WHERE id = ? AND processed_at IS NULL
                FOR UPDATE SKIP LOCKED
                """;
        List<OutboxEvent> rows = jdbcTemplate.query(sql, (rs, rowNum) ->
                new OutboxEvent(
                        rs.getObject("id", UUID.class),
                        rs.getObject("order_id", UUID.class),
                        rs.getBigDecimal("total_amount"),
                        rs.getTimestamp("occurred_at").toInstant(),
                        rs.getInt("attempts")), id);
        return rows.stream().findFirst();
    }

    @Override
    public void markProcessed(UUID id, Instant now) {
        jdbcTemplate.update(
                "UPDATE orders_outbox SET processed_at = ?, last_error = NULL WHERE id = ?",
                Timestamp.from(now), id);
    }

    @Override
    public void markFailed(
            UUID id, int attempts, Instant nextAttemptAt, String lastError) {
        jdbcTemplate.update("""
                UPDATE orders_outbox
                SET attempts = ?, next_attempt_at = ?, last_error = ?
                WHERE id = ?
                """, attempts, Timestamp.from(nextAttemptAt), lastError, id);
    }
}
