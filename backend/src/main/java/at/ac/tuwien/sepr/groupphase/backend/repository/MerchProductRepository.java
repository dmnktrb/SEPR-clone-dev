package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchProductRepository extends JpaRepository<MerchProduct, Long> {
}
