package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findOrderByUserId(Long id);

    @Query("""
    SELECT o FROM Order o WHERE o.id = :orderId
        """)
    List<Order> findAllBasedOnId(@Param("orderId") Long orderId);

    @Modifying
    @Query("UPDATE Order o SET o.price = :price WHERE o.id = :orderId")
    void changePriceOfOrder(@Param("orderId") Long orderId, @Param("price") Long price);

    Order getOrderById(Long id);

    @Modifying
    @Query("DELETE FROM Order o WHERE o.id = :orderId")
    void deleteOrder(@Param("orderId") Long orderId);
}
