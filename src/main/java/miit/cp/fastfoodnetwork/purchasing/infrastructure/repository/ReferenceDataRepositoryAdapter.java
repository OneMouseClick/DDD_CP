package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.model.ProductInfo;
import miit.cp.fastfoodnetwork.purchasing.application.model.SupplierInfo;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.ReferenceDataPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class ReferenceDataRepositoryAdapter implements ReferenceDataPort {

    private final SupplierJpaRepository supplierRepository;
    private final ProductJpaRepository productRepository;

    public ReferenceDataRepositoryAdapter(
            SupplierJpaRepository supplierRepository,
            ProductJpaRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Optional<SupplierInfo> findSupplier(UUID id) {
        return supplierRepository.findById(id)
                .map(entity -> new SupplierInfo(entity.getId(), entity.getName()));
    }

    @Override
    public Optional<ProductInfo> findProduct(UUID id) {
        return productRepository.findById(id)
                .map(entity -> new ProductInfo(
                        entity.getId(), entity.getName(), entity.getUnit()));
    }

    @Override
    public List<SupplierInfo> findAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(entity -> new SupplierInfo(entity.getId(), entity.getName()))
                .toList();
    }

    @Override
    public List<ProductInfo> findAllProducts() {
        return productRepository.findAll().stream()
                .map(entity -> new ProductInfo(
                        entity.getId(), entity.getName(), entity.getUnit()))
                .toList();
    }
}
