package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MerchProductRepository extends JpaRepository<MerchProduct, Long> {

    @Query("SELECT m from MerchProduct m WHERE "
        + "(:artistId IS NULL OR m.artist.id >= :artistId) "
        + "AND (:maxPrice IS NULL OR m.price <= :maxPrice) "
        + "AND (:category IS NULL OR m.category = :category) "
        + "AND (:userPoints IS NULL OR (m.price <= :userPoints/10 AND m.reward = true)) " // only those who can be bought with reward points
    )
    List<MerchProduct> findMerchProductByFilter(
        @Param("artistId") Long artistId,
        @Param("maxPrice") Long maxPrice,
        @Param("category") MerchCategory category,
        @Param("userPoints") int userPoints // amount of loyalty points the user has, taken into account if user activates option to see prods he can buy with his points
    );
}
