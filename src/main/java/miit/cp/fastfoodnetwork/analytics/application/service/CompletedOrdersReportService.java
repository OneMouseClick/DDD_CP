package miit.cp.fastfoodnetwork.analytics.application.service;

import java.time.Instant;
import java.time.LocalDate;
import miit.cp.fastfoodnetwork.analytics.application.port.in.CompletedOrdersReportUseCase;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersQueryPort;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.RestaurantDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompletedOrdersReportService implements CompletedOrdersReportUseCase {

    private final CompletedOrdersQueryPort queryPort;

    public CompletedOrdersReportService(CompletedOrdersQueryPort queryPort) {
        this.queryPort = queryPort;
    }

    @Override
    public CompletedOrdersReport getReport(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new InvalidDataException("Период отчёта обязателен");
        }
        if (from.isAfter(to)) {
            throw new InvalidDataException("Начало периода не может быть позже окончания");
        }
        Instant fromInclusive = from.atStartOfDay(RestaurantDate.RESTAURANT_ZONE).toInstant();
        Instant toExclusive = to.plusDays(1)
                .atStartOfDay(RestaurantDate.RESTAURANT_ZONE)
                .toInstant();
        CompletedOrdersReport result = queryPort.loadReport(fromInclusive, toExclusive);
        return new CompletedOrdersReport(
                from, to, result.orderCount(), result.totalAmount());
    }
}
