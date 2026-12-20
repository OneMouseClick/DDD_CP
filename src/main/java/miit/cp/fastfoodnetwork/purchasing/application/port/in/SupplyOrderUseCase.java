package miit.cp.fastfoodnetwork.purchasing.application.port.in;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.ChangeSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RemoveSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;

public interface SupplyOrderUseCase {

    SupplyOrder createDraft(CreateSupplyOrderCommand command);

    SupplyOrder addLine(AddSupplyOrderLineCommand command);

    SupplyOrder changeLine(ChangeSupplyOrderLineCommand command);

    SupplyOrder removeLine(RemoveSupplyOrderLineCommand command);

    SupplyOrder send(UUID supplyOrderId);

    SupplyOrder registerSupplierResponse(RegisterSupplierResponseCommand command);

    SupplyOrder get(UUID supplyOrderId);

    List<SupplyOrder> findAll();
}
