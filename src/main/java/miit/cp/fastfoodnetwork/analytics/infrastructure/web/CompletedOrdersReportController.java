package miit.cp.fastfoodnetwork.analytics.infrastructure.web;

import java.time.LocalDate;
import miit.cp.fastfoodnetwork.analytics.application.port.in.CompletedOrdersReportUseCase;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class CompletedOrdersReportController {

    private final CompletedOrdersReportUseCase useCase;

    public CompletedOrdersReportController(CompletedOrdersReportUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/completed-orders")
    public CompletedOrdersReportResponse report(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        CompletedOrdersReport report = useCase.getReport(from, to);
        return new CompletedOrdersReportResponse(
                report.from(), report.to(), report.orderCount(), report.totalAmount());
    }
}
