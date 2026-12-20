package miit.cp.fastfoodnetwork.analytics.infrastructure.web;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompletedOrdersReportResponse(
        LocalDate from,
        LocalDate to,
        long orderCount,
        BigDecimal totalAmount) {
}
