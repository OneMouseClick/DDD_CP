package miit.cp.fastfoodnetwork.inventory.application.port.out;

import java.util.List;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;

public interface CriticalStockAlertRepository {

    void save(CriticalStockAlert alert);

    List<CriticalStockAlert> findAll();
}
