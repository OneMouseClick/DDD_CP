package miit.cp.fastfoodnetwork.analytics.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersQueryPort;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;
import miit.cp.fastfoodnetwork.analytics.application.service.CompletedOrdersReportService;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import org.junit.jupiter.api.Test;

class CompletedOrdersReportServiceTest {

    @Test
    void reportBoundsUseRestaurantTimezoneInclusiveDays() {
        RecordingQueryPort queryPort = new RecordingQueryPort();
        CompletedOrdersReportService service = new CompletedOrdersReportService(queryPort);

        CompletedOrdersReport report = service.getReport(
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20));

        assertEquals(2, report.orderCount());
        assertEquals(new BigDecimal("700.00"), report.totalAmount());
        assertEquals(Instant.parse("2026-12-19T21:00:00Z"), queryPort.from);
        assertEquals(Instant.parse("2026-12-20T21:00:00Z"), queryPort.to);
    }

    @Test
    void invertedPeriodIsRejected() {
        CompletedOrdersReportService service =
                new CompletedOrdersReportService(new RecordingQueryPort());

        assertThrows(InvalidDataException.class, () -> service.getReport(
                LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 20)));
    }

    private static final class RecordingQueryPort implements CompletedOrdersQueryPort {

        private Instant from;
        private Instant to;

        @Override
        public CompletedOrdersReport loadReport(Instant fromInclusive, Instant toExclusive) {
            from = fromInclusive;
            to = toExclusive;
            return new CompletedOrdersReport(
                    null, null, 2, new BigDecimal("700.00"));
        }
    }
}
