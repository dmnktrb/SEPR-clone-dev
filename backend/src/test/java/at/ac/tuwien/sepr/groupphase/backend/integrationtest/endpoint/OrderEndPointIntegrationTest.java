package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.type.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class OrderEndPointIntegrationTest {

    @Autowired private org.springframework.test.web.servlet.MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Autowired private ApplicationUserRepository applicationUserRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private VenueRepository venueRepository;
    @Autowired private FloorplanRepository floorplanRepository;
    @Autowired private PerformanceRepository performanceRepository;
    @Autowired private SeatRepository seatRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private TicketRepository ticketRepository;

    /*
    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void deleteCompleteOrder_ValidOrder_marksAllTicketsCancelled() throws Exception {
        ApplicationUser user = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Alice").withLastName("Smith")
                .withEmail("user@example.com").withPassword("pw")
                .build()
        );

        Event event = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Symphony")
                .withCategory(Category.CONCERT)
                .withDescription("Desc")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );
        Venue venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Opera House")
                .withStreet("Main St")
                .withCity("Vienna")
                .withZipCode("1010")
                .withCountry("Austria")
                .build()
        );
        Floorplan fp = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan().withName("Orchestra").build()
        );
        Performance perf = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withEvent(event).withVenue(venue).withFloorplan(fp)
                .withStartDate(LocalDateTime.now().plusDays(3))
                .withEndDate(LocalDateTime.now().plusDays(5))
                .withSaleFigures(0L)
                .withEconomicalPrice(50L)
                .withStandardPrice(100L)
                .withStandingPrice(30L)
                .withVipPrice(200L)
                .build()
        );
        Seat seat1 = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1).withColNr(1)
                .build()
        );
        Seat seat2 = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp)
                .withSeatCategory(SeatCategory.VIP)
                .withRowNr(1).withColNr(2)
                .build()
        );

        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(150f)
                .withOrderDate(LocalDateTime.now().plusDays(3))
                .withOrderType(OrderType.TICKET)
                .withCountry("Country")
                .withStreet("Main St")
                .withCity("Vienna")
                .withHouseNr("10")
                .withZipCode(123)
                .withLastName("Smith")
                .withFirstName("Alice")
                .build()
        );

        Ticket t1 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user).withOrder(order).withPerformance(perf)
                .withSeat(seat1)
                .withPrice(100L)
                .withPaymentStatus(PaymentStatus.PAYED)
                .build()
        );
        Ticket t2 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user).withOrder(order).withPerformance(perf)
                .withSeat(seat2)
                .withPrice(200L)
                .withPaymentStatus(PaymentStatus.PAYED)
                .build()
        );

        mockMvc.perform(put("/api/v1/orders/deleteCompleteOrder/{id}", order.getId())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        Ticket reloaded1 = ticketRepository.findById(t1.getId()).orElseThrow();
        Ticket reloaded2 = ticketRepository.findById(t2.getId()).orElseThrow();

        Order newOrder = reloaded1.getOrder();
        assertThat("Ticket1 should now belong to a different order",
            newOrder.getId(), is((equalTo(order.getId()))));
        newOrder = reloaded2.getOrder();
        assertThat("Ticket2 should now belong to a different order",
            newOrder.getId(), is((equalTo(order.getId()))));
        assertThat(newOrder.getOrderType(), is(OrderType.CANCELLATION));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void deleteCompleteOrder_NonexistentOrder_returns422() throws Exception {
        mockMvc.perform(put("/api/v1/orders/deleteCompleteOrder/{id}", -99L)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnprocessableEntity());
    }
     */
}
