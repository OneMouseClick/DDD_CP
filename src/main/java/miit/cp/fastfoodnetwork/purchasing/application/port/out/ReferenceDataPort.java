package miit.cp.fastfoodnetwork.purchasing.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.model.ProductInfo;
import miit.cp.fastfoodnetwork.purchasing.application.model.SupplierInfo;

public interface ReferenceDataPort {

    Optional<SupplierInfo> findSupplier(UUID id);

    Optional<ProductInfo> findProduct(UUID id);

    List<SupplierInfo> findAllSuppliers();

    List<ProductInfo> findAllProducts();
}
