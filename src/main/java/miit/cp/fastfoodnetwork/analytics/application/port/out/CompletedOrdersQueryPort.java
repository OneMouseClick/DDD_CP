package miit.cp.fastfoodnetwork.analytics.application.port.out;

import java.time.Instant;
import miit.cp.fastfoodnetwork.analytics.application.query.CompletedOrdersReport;

public interface CompletedOrdersQueryPort {

    CompletedOrdersReport loadReport(Instant fromInclusive, Instant toExclusive);
}
