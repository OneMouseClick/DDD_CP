package miit.cp.fastfoodnetwork.purchasing.infrastructure.web;

import java.util.List;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.ReferenceDataPort;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.ProductResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.SupplierResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reference")
public class ReferenceDataController {

    private final ReferenceDataPort referenceDataPort;

    public ReferenceDataController(ReferenceDataPort referenceDataPort) {
        this.referenceDataPort = referenceDataPort;
    }

    @GetMapping("/suppliers")
    public List<SupplierResponse> suppliers() {
        return referenceDataPort.findAllSuppliers().stream()
                .map(PurchasingDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/products")
    public List<ProductResponse> products() {
        return referenceDataPort.findAllProducts().stream()
                .map(PurchasingDtoMapper::toResponse)
                .toList();
    }
}
