package miit.cp.fastfoodnetwork.analytics.infrastructure.clickhouse;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersQueryPort;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClickHouseCompletedOrdersQueryAdapter implements CompletedOrdersQueryPort {

    private final JdbcTemplate clickHouseJdbcTemplate;

    public ClickHouseCompletedOrdersQueryAdapter(
            @Value("${clickhouse.url}") String url,
            @Value("${clickhouse.username}") String username,
            @Value("${clickhouse.password}") String password) {
        this.clickHouseJdbcTemplate = new JdbcTemplate(
                new org.springframework.jdbc.datasource.DriverManagerDataSource(
                        url, username, password));
    }

    @Override
    public CompletedOrdersReport loadReport(Instant fromInclusive, Instant toExclusive) {
        String sql = """
                SELECT count() AS order_count, coalesce(sum(total_amount), 0) AS total_amount
                FROM completed_orders FINAL
                WHERE completed_at >= ? AND completed_at < ?
                """;
        return clickHouseJdbcTemplate.query(sql, ps -> {
            ps.setTimestamp(1, Timestamp.from(fromInclusive));
            ps.setTimestamp(2, Timestamp.from(toExclusive));
        }, rs -> {
            if (!rs.next()) {
                return new CompletedOrdersReport(null, null, 0, BigDecimal.ZERO);
            }
            return new CompletedOrdersReport(
                    null, null, rs.getLong("order_count"), rs.getBigDecimal("total_amount"));
        });
    }
}
