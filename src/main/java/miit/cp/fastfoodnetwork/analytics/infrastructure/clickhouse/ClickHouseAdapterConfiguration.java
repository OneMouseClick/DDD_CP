package miit.cp.fastfoodnetwork.analytics.infrastructure.clickhouse;

import java.nio.charset.StandardCharsets;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ClickHouseAdapterConfiguration {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ClickHouseAdapterConfiguration.class);

    private final JdbcTemplate clickHouseJdbcTemplate;
    private final ResourceLoader resourceLoader;
    private final boolean schemaEnabled;
    private final String schemaPath;

    public ClickHouseAdapterConfiguration(
            @Value("${clickhouse.url}") String url,
            @Value("${clickhouse.username}") String username,
            @Value("${clickhouse.password}") String password,
            @Value("${app.analytics.clickhouse-schema:true}") boolean schemaEnabled,
            @Value("${app.analytics.clickhouse-schema-path:classpath:db/clickhouse/V1__create_completed_orders.sql}")
            String schemaPath,
            ResourceLoader resourceLoader) {
        DataSource dataSource = new DriverManagerDataSource(url, username, password);
        this.clickHouseJdbcTemplate = new JdbcTemplate(dataSource);
        this.resourceLoader = resourceLoader;
        this.schemaEnabled = schemaEnabled;
        this.schemaPath = schemaPath;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeSchema() {
        try {
            ensureSchema();
        } catch (Exception exception) {
            LOGGER.warn(
                    "ClickHouse пока недоступен, схема будет создана при восстановлении: {}",
                    exception.getMessage());
        }
    }

    public synchronized void ensureSchema() {
        if (!schemaEnabled) {
            return;
        }
        try {
            Resource resource = resourceLoader.getResource(schemaPath);
            String sql = resource.getContentAsString(StandardCharsets.UTF_8);
            clickHouseJdbcTemplate.execute(sql);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Не удалось инициализировать схему ClickHouse", exception);
        }
    }
}
