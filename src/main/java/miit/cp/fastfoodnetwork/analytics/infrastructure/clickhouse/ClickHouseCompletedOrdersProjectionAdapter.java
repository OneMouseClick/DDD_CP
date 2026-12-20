package miit.cp.fastfoodnetwork.analytics.infrastructure.clickhouse;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersProjectionPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClickHouseCompletedOrdersProjectionAdapter
        implements CompletedOrdersProjectionPort {

    private final JdbcTemplate clickHouseJdbcTemplate;

    public ClickHouseCompletedOrdersProjectionAdapter(
            @Value("${clickhouse.url}") String url,
            @Value("${clickhouse.username}") String username,
            @Value("${clickhouse.password}") String password) {
        this.clickHouseJdbcTemplate = new JdbcTemplate(
                new org.springframework.jdbc.datasource.DriverManagerDataSource(
                        url, username, password));
    }

    @Override
    public void upsertCompletedOrder(
            UUID eventId, UUID orderId, BigDecimal totalAmount, Instant completedAt) {
        String sql = """
                INSERT INTO completed_orders
                    (event_id, order_id, restaurant_id, total_amount, completed_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        clickHouseJdbcTemplate.update(sql, ps -> {
            ps.setString(1, eventId.toString());
            ps.setString(2, orderId.toString());
            ps.setString(3, "demo-restaurant");
            ps.setBigDecimal(4, totalAmount);
            ps.setTimestamp(5, Timestamp.from(completedAt));
            ps.setTimestamp(6, Timestamp.from(Instant.now()));
        });
    }
}
