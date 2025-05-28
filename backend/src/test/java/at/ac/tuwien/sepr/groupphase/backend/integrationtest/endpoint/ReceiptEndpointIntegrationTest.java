package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.rowset.serial.SerialBlob;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;



import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ReceiptEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private VenueRepository venueRepository;

    private Ticket testTicket1;
    private Ticket testTicket2;
    private Ticket testTicket3;
    private Ticket testTicket4;
    private Ticket testTicket5;

    @BeforeEach
    void setup() {

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
                .build()
        );

        Order testOrder1 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withHouseNr(applicationUser.getHouseNr())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder2 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withHouseNr(applicationUser.getHouseNr())
                .withCity(applicationUser.getCity())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .build()
        );

        Order testOrder3 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(3))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withHouseNr(applicationUser.getHouseNr())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .build()
        );

        Order testOrder4 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(4))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withHouseNr(applicationUser.getHouseNr())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .build()
        );

        Order testOrder5 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(5))
                .withOrderType(OrderType.MERCH)
                .withFirstName(applicationUser.getFirstName())
                .withLastName(applicationUser.getLastName())
                .withStreet(applicationUser.getStreet())
                .withCity(applicationUser.getCity())
                .withHouseNr(applicationUser.getHouseNr())
                .withZipCode(applicationUser.getZipCode())
                .withCountry(applicationUser.getCountry())
                .build()
        );

        Event event1 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert1")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Floorplan floorplan = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("Stage M")
                .build()
        );

        Seat seat = this.seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withSeatCategory(SeatCategory.STANDARD)
                .withColNr(5)
                .withRowNr(3)
                .withFloorplan(floorplan)
                .build()
        );

        Venue venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Somewhere")
                .withStreet("Gartengasse")
                .withCity("Vienna")
                .withZipCode("0")
                .withCountry("Austria")
                .build()
        );

        Performance performance1 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event1)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        this.testTicket1 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.RESERVED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder1)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket2 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.CANCELLED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder2)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket3 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.CANCELLED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder3)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket4 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder5)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

        this.testTicket5 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPrice(200L)
                .withUuid(UUID.randomUUID())
                .withOrder(testOrder5)
                .withPerformance(performance1)
                .withSeat(seat)
                .withUser(applicationUser)
                .build()
        );

    }

    @Test
    @WithMockUser(roles = "USER")
    @Transactional
    void fetchCreateInvoiceByOrderId_shouldReturnInvoiceDto_whenAuthorized() throws Exception{
        Long orderId = this.testTicket1.getOrder().getId();

        mockMvc.perform(post("/api/v1/receipts/invoice/{orderId}", orderId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.invoiceId").isNotEmpty())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.customerId").value(testTicket1.getUser().getId()))
            .andExpect(jsonPath("$.customerName").value(testTicket1.getUser().getFirstName() + " " + testTicket1.getUser().getLastName()))
            .andExpect(jsonPath("$.customerEmail").value(testTicket1.getUser().getEmail()))
            .andExpect(jsonPath("$.customerCountry").value(testTicket1.getUser().getCountry()))
            .andExpect(jsonPath("$.customerStreet").value(testTicket1.getUser().getStreet()))
            .andExpect(jsonPath("$.customerHouseNumber").value(testTicket1.getUser().getHouseNr()))
            .andExpect(jsonPath("$.customerCity").value(testTicket1.getUser().getCity()))
            .andExpect(jsonPath("$.eventName").value(testTicket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$.venueEvent").value(testTicket1.getPerformance().getVenue().getName()))
            .andExpect(jsonPath("$.totalPrice").value(testTicket1.getOrder().getPrice()))
            .andExpect(jsonPath("$.paymentStatusEnum").value(testTicket1.getPaymentStatus().toString()))
            .andExpect(jsonPath("$.order").isArray())
            .andExpect(jsonPath("$.order.length()").value(1));

    }

    @Test
    @WithMockUser(roles = "USER")
    @Transactional
    void fetchCreateInvoiceByOrderId_shouldReturnInvoiceDtoWithTwoTickets_whenAuthorized() throws Exception{
        Long orderId = this.testTicket5.getOrder().getId();

        mockMvc.perform(post("/api/v1/receipts/invoice/{orderId}", orderId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())

            .andExpect(jsonPath("$.invoiceId").isNotEmpty())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.customerId").value(testTicket5.getUser().getId()))
            .andExpect(jsonPath("$.customerName").value(testTicket5.getUser().getFirstName() + " " + testTicket5.getUser().getLastName()))
            .andExpect(jsonPath("$.customerEmail").value(testTicket5.getUser().getEmail()))
            .andExpect(jsonPath("$.customerCountry").value(testTicket5.getUser().getCountry()))
            .andExpect(jsonPath("$.customerStreet").value(testTicket5.getUser().getStreet()))
            .andExpect(jsonPath("$.customerHouseNumber").value(testTicket5.getUser().getHouseNr()))
            .andExpect(jsonPath("$.customerCity").value(testTicket5.getUser().getCity()))
            .andExpect(jsonPath("$.eventName").value(testTicket5.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$.venueEvent").value(testTicket5.getPerformance().getVenue().getName()))
            .andExpect(jsonPath("$.totalPrice").value(testTicket5.getOrder().getPrice()))
            .andExpect(jsonPath("$.paymentStatusEnum").value(testTicket5.getPaymentStatus().toString()))

            .andExpect(jsonPath("$.invoiceId").isNotEmpty())
            .andExpect(jsonPath("$.orderId").value(orderId))
            .andExpect(jsonPath("$.customerId").value(testTicket4.getUser().getId()))
            .andExpect(jsonPath("$.customerName").value(testTicket4.getUser().getFirstName() + " " + testTicket4.getUser().getLastName()))
            .andExpect(jsonPath("$.customerEmail").value(testTicket4.getUser().getEmail()))
            .andExpect(jsonPath("$.customerCountry").value(testTicket4.getUser().getCountry()))
            .andExpect(jsonPath("$.customerStreet").value(testTicket4.getUser().getStreet()))
            .andExpect(jsonPath("$.customerHouseNumber").value(testTicket4.getUser().getHouseNr()))
            .andExpect(jsonPath("$.customerCity").value(testTicket4.getUser().getCity()))
            .andExpect(jsonPath("$.eventName").value(testTicket4.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$.venueEvent").value(testTicket4.getPerformance().getVenue().getName()))
            .andExpect(jsonPath("$.totalPrice").value(testTicket4.getOrder().getPrice()))
            .andExpect(jsonPath("$.paymentStatusEnum").value(testTicket4.getPaymentStatus().toString()))

            .andExpect(jsonPath("$.order").isArray())
            .andExpect(jsonPath("$.order.length()").value(2));

    }







}
