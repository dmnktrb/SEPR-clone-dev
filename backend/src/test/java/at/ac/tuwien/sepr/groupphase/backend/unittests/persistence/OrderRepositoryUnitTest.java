package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
@Transactional
public class OrderRepositoryUnitTest {

    @Autowired private OrderRepository orderRepository;
    @Autowired private ApplicationUserRepository userRepository;

    private ApplicationUser user;
    private Order order;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        userRepository.deleteAll();

        user = new ApplicationUser.Builder()
            .withFirstName("Repo")
            .withLastName("Tester")
            .withEmail("repo@test.com")
            .withPassword("pw")
            .build();
        user = userRepository.save(user);

        order = new Order();
        order.setUser(user);
        order.setPrice(500L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderType(OrderType.TICKET);
        order.setFirstName(user.getFirstName());
        order.setLastName(user.getLastName());
        order.setCountry(user.getCountry());
        order.setStreet(user.getStreet());
        order.setCity(user.getCity());
        order.setHouseNr(user.getHouseNr());
        order.setZipCode(user.getZipCode());
        order = orderRepository.save(order);
    }

    @Test
    void givenExistingOrder_whenFindAllBasedOnId_thenReturnListContainingIt() {
        List<Order> found = orderRepository.findAllBasedOnId(order.getId());

        assertAll(
            () -> assertNotNull(found),
            () -> assertEquals(1, found.size()),
            () -> assertEquals(order.getId(), found.get(0).getId())
        );
    }

    @Test
    void givenExistingOrder_whenGetOrderById_thenReturnIt() {
        Order fetched = orderRepository.getOrderById(order.getId());

        assertAll(
            () -> assertNotNull(fetched),
            () -> assertEquals(order.getId(), fetched.getId()),
            () -> assertEquals(500L, fetched.getPrice())
        );
    }

    @Test
    void givenExistingOrder_whenChangePriceOfOrder_thenPriceIsUpdated() {
        orderRepository.changePriceOfOrder(order.getId(), 500L);
        Order updated = orderRepository.getOrderById(order.getId());

        assertAll(
            () -> assertEquals(500L, updated.getPrice())
        );
    }

    @Test
    void givenExistingOrder_whenDeleteOrder_thenItIsRemoved() {
        orderRepository.deleteOrder(order.getId());

        assertAll(
            () -> assertFalse(orderRepository.existsById(order.getId()))
        );
    }
}
