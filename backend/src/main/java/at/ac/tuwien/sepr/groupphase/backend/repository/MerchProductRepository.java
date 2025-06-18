package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.type.MerchCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MerchProductRepository extends JpaRepository<MerchProduct, Long> {

    @Query("SELECT m FROM MerchProduct m LEFT JOIN m.artist a WHERE "
        + "(:productName IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :productName, '%'))) "
        + "AND (:artistName IS NULL OR (a IS NOT NULL AND LOWER(a.artistName) LIKE LOWER(CONCAT('%', :artistName, '%')))) "
        + "AND (:maxPrice IS NULL OR m.price <= :maxPrice) "
        + "AND (:category IS NULL OR m.category = :category) "
        + "AND (:onlyAffordableRewards = false OR (m.reward = true AND m.price <= :userPoints))")
    List<MerchProduct> findMerchProductByFilter(
        @Param("productName") String productName,
        @Param("artistName") String artistName,
        @Param("maxPrice") Long maxPrice,
        @Param("category") MerchCategory category,
        @Param("userPoints") Long userPointsAsMoney, // amount of loyalty points the user has, taken into account if user activates option to see prods he can buy with his points
        @Param("onlyAffordableRewards") boolean onlyAffordableRewards // if true, only products marked as rewards and with enough points for them will be displayed
    );

    @Query("""
            SELECT o
            FROM Order o
            JOIN o.user u
            JOIN MerchProduct mp ON o MEMBER OF mp.orders
            WHERE u.email = :email
              AND o.orderType = 'MERCH'
              AND (:input IS NULL OR LOWER(REPLACE(mp.name, ' ', '')) LIKE LOWER(CONCAT('%', REPLACE(:input, ' ', ''), '%')))
            ORDER BY o.orderDate DESC
        """)
    List<Order> findMerchOrderIdsAndDatesByUserEmailAndOptionalInput(
        @Param("email") String email,
        @Param("input") String input
    );


    @Query(value = """
                SELECT mp.*
                FROM merch_product_orders mpo
                JOIN merch_product mp ON mpo.merch_product_id = mp.id
                WHERE mpo.order_id = :orderId
        """, nativeQuery = true)
    List<MerchProduct> findMerchProductsByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT o.price FROM Order o WHERE o.id = :orderId")
    Long findTotalPriceByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT m.orderDate FROM Order m WHERE m.id = :orderId")
    LocalDateTime getDateOfOrder(@Param("orderId") Long orderId);



}
