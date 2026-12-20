package miit.cp.fastfoodnetwork.analytics.application.query;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompletedOrdersReport(
        LocalDate from,
        LocalDate to,
        long orderCount,
        BigDecimal totalAmount) {
}
