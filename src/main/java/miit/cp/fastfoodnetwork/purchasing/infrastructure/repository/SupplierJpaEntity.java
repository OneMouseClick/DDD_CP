package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "purchasing_supplier")
public class SupplierJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    protected SupplierJpaEntity() {
    }

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }
}
