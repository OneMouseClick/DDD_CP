package miit.cp.fastfoodnetwork.analytics.application.port.in;

import java.time.LocalDate;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;

public interface CompletedOrdersReportUseCase {

    CompletedOrdersReport getReport(LocalDate from, LocalDate to);
}
