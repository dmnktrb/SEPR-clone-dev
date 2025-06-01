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
        + "(:artistName IS NULL OR LOWER(m.artist.artistName) LIKE LOWER(CONCAT('%', :artistName, '%'))) "
        + "AND (:maxPrice IS NULL OR m.price <= :maxPrice) "
        + "AND (:category IS NULL OR m.category = :category) "
        + "AND (:onlyAffordableRewards = false OR (m.reward = true AND  m.price <= :userPoints)) " //10pts = 100Cent => 1pt = 10ct
    )
    List<MerchProduct> findMerchProductByFilter(
        @Param("artistName") String artistName,
        @Param("maxPrice") Long maxPrice,
        @Param("category") MerchCategory category,
        @Param("userPoints") Long userPointsAsMoney, // amount of loyalty points the user has, taken into account if user activates option to see prods he can buy with his points
        @Param("onlyAffordableRewards") boolean onlyAffordableRewards // if true, only products marked as rewards and with enough points for them will be displayed
    );
}
