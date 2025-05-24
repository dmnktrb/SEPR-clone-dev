package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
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
import static org.hamcrest.Matchers.startsWith;import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;



import javax.sql.rowset.serial.SerialBlob;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
class TicketEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TicketRepository ticketRepository;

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

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_noTicketsFound_returnsEmptyList200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Something good in the old bad days",
            "ALL"
        );
    private Ticket ticket1;
    private Ticket ticket2;
    private Ticket ticket3;
    private Ticket ticket4;
    private Ticket ticket5;


    @BeforeEach
    public void beforeEach() {
        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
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

        Event event2 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert2")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event3 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert3")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event4 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert4")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );

        Event event5 = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert5")
                .withCategory(Category.CONCERT)
                .withDescription("Look")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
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

        Floorplan floorplan = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("Stage M")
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

        Performance performance2 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event2)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance3 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event3)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance4 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event4)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Performance performance5 = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event5)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        Order testOrder1 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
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
                .build()
        );

        Order testOrder3 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(3))
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder4 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(4))
                .withOrderType(OrderType.MERCH)
                .build()
        );

        Order testOrder5 = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now().plusDays(5))
                .withOrderType(OrderType.MERCH)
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


        this.ticket1 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance1)
            .withPrice(2000L)
            .withPaymentStatus(PaymentStatus.PAYED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder1)
            .withSeat(seat)
            .build();


        this.ticket2 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance2)
            .withPrice(200L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder2)
            .withSeat(seat)
            .build();

        this.ticket3 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance3)
            .withPrice(1000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder3)
            .withSeat(seat)
            .build();


        this.ticket4 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance4)
            .withPrice(8000L)
            .withPaymentStatus(PaymentStatus.RESERVED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder4)
            .withSeat(seat)
            .build();

        this.ticket5 = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance5)
            .withPrice(3000L)
            .withPaymentStatus(PaymentStatus.CANCELLED)
            .withUuid(UUID.randomUUID())
            .withOrder(testOrder5)
            .withSeat(seat)
            .build();

    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledValidInput_returns200() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "ALL"
        );

        ticketRepository.save(ticket1);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket1.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithNoInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "ALL"
        );


        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(5))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket1.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[1].order[0].price").value(ticket2.getPrice()))
            .andExpect(jsonPath("$[1].order[0].seatCategory").value(ticket2.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[1].totalPriceOrder").value(ticket2.getOrder().getPrice()))
            .andExpect(jsonPath("$[1].eventName").value(ticket2.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[1].paymentStatusEnum").value(ticket2.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[2].order[0].price").value(ticket3.getPrice()))
            .andExpect(jsonPath("$[2].order[0].seatCategory").value(ticket3.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[2].totalPriceOrder").value(ticket3.getOrder().getPrice()))
            .andExpect(jsonPath("$[2].eventName").value(ticket3.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[2].paymentStatusEnum").value(ticket3.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[3].order[0].price").value(ticket4.getPrice()))
            .andExpect(jsonPath("$[3].order[0].seatCategory").value(ticket4.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[3].totalPriceOrder").value(ticket4.getOrder().getPrice()))
            .andExpect(jsonPath("$[3].eventName").value(ticket4.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[3].paymentStatusEnum").value(ticket4.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[4].order[0].price").value(ticket5.getPrice()))
            .andExpect(jsonPath("$[4].order[0].seatCategory").value(ticket5.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[4].totalPriceOrder").value(ticket5.getOrder().getPrice()))
            .andExpect(jsonPath("$[4].eventName").value(ticket5.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[4].paymentStatusEnum").value(ticket5.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithNotFullInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "ALL"
        );


        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(5))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket1.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[1].order[0].price").value(ticket2.getPrice()))
            .andExpect(jsonPath("$[1].order[0].seatCategory").value(ticket2.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[1].totalPriceOrder").value(ticket2.getOrder().getPrice()))
            .andExpect(jsonPath("$[1].eventName").value(ticket2.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[1].paymentStatusEnum").value(ticket2.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[2].order[0].price").value(ticket3.getPrice()))
            .andExpect(jsonPath("$[2].order[0].seatCategory").value(ticket3.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[2].totalPriceOrder").value(ticket3.getOrder().getPrice()))
            .andExpect(jsonPath("$[2].eventName").value(ticket3.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[2].paymentStatusEnum").value(ticket3.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[3].order[0].price").value(ticket4.getPrice()))
            .andExpect(jsonPath("$[3].order[0].seatCategory").value(ticket4.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[3].totalPriceOrder").value(ticket4.getOrder().getPrice()))
            .andExpect(jsonPath("$[3].eventName").value(ticket4.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[3].paymentStatusEnum").value(ticket4.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[4].order[0].price").value(ticket5.getPrice()))
            .andExpect(jsonPath("$[4].order[0].seatCategory").value(ticket5.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[4].totalPriceOrder").value(ticket5.getOrder().getPrice()))
            .andExpect(jsonPath("$[4].eventName").value(ticket5.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[4].paymentStatusEnum").value(ticket5.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithFullInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert1",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchALLWithWrongInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock C0nCert",
            "ALL"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rocky",
            "ALL"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert9",
            "ALL"
        );

        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "9Rock Concert1",
            "ALL"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto3)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto4)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWidthNoInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "PAYED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket1.getPaymentStatus().toString()));

    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWithInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "PAYED"
        );


        ticketRepository.save(ticket1);
        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket1.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket1.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket1.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket1.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket1.getPaymentStatus().toString()));

    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchPAYEDWithWrongInputTitle_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concertt",
            "PAYED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert2",
            "PAYED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "4Rock Concert4",
            "PAYED"
        );


        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert:",
            "PAYED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto3)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto4)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithNoInputField_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        LocalDateTime start = ticket.getPerformance().getStartDate();
        String expectedPrefix = start.truncatedTo(ChronoUnit.MINUTES)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        LocalDateTime start = ticket.getPerformance().getStartDate();
        String expectedPrefix = start.truncatedTo(ChronoUnit.MINUTES)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket3.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket3.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket3.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket3.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket3.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[1].order[0].price").value(ticket5.getPrice()))
            .andExpect(jsonPath("$[1].order[0].seatCategory").value(ticket5.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[1].totalPriceOrder").value(ticket5.getOrder().getPrice()))
            .andExpect(jsonPath("$[1].eventName").value(ticket5.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[1].paymentStatusEnum").value(ticket5.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithInputField_GetPerformancesSortedByDate_returns200() throws Exception {


        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert3",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert5",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket3.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket3.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket3.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket3.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket3.getPaymentStatus().toString()));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory")
                .value(ticket.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder")
                .value(ticket.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName")
                .value(ticket.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].performanceDate", startsWith(expectedPrefix)))
            .andExpect(jsonPath("$[0].paymentStatusEnum")
                .value(ticket.getPaymentStatus().toString()));
            .andExpect(jsonPath("$[0].order[0].seatCategory")
                .value(ticket.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder")
                .value(ticket.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName")
                .value(ticket.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].performanceDate", startsWith(expectedPrefix)))
            .andExpect(jsonPath("$[0].paymentStatusEnum")
                .value(ticket.getPaymentStatus().toString()));
            .andExpect(jsonPath("$[0].order[0].price").value(ticket5.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket5.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket5.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket5.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket5.getPaymentStatus().toString()));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto3)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket3.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket3.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket3.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket3.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket3.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[1].order[0].price").value(ticket5.getPrice()))
            .andExpect(jsonPath("$[1].order[0].seatCategory").value(ticket5.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[1].totalPriceOrder").value(ticket5.getOrder().getPrice()))
            .andExpect(jsonPath("$[1].eventName").value(ticket5.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[1].paymentStatusEnum").value(ticket5.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchCANCELLEDWithWrongInputField_GetPerformancesSortedByDate_returns200() throws Exception {


        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concertd",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 0",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 3",
            "CANCELLED"
        );

        SearchMyTicketsDto searchDto4 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock C0ncert",
            "CANCELLED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto3)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto4)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithNoInputField_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket2.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket2.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket2.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket2.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket2.getPaymentStatus().toString()))
            .andExpect(jsonPath("$[1].order[0].price").value(ticket4.getPrice()))
            .andExpect(jsonPath("$[1].order[0].seatCategory").value(ticket4.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[1].totalPriceOrder").value(ticket4.getOrder().getPrice()))
            .andExpect(jsonPath("$[1].eventName").value(ticket4.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[1].paymentStatusEnum").value(ticket4.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithFullInputField_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert2",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert4",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket2.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket2.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket2.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket2.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket2.getPaymentStatus().toString()));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket4.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket4.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket4.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket4.getPerformance().getEvent().getName()))

            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket4.getPaymentStatus().toString()));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseFilledWith5TicketsSearchRESERVEDWithWrongInputField_GetPerformancesSortedByDate_returns200() throws Exception {
        SearchMyTicketsDto searchDto1 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 4",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto2 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concer70",
            "RESERVED"
        );

        SearchMyTicketsDto searchDto3 = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert 2",
            "RESERVED"
        );

        ticketRepository.save(ticket1);
        ticketRepository.save(ticket2);
        ticketRepository.save(ticket3);
        ticketRepository.save(ticket4);
        ticketRepository.save(ticket5);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto1)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto2)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto3)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseNotFilledNoTicketsFound_returnsEmptyList200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Something good in the old bad days",
            "ALL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseNotFilledValidInput_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Testing stuff",
            "ALL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidInputTooLongInput_returns422() throws Exception {
        String a = "";
        for (int i = 0; i < 300; i++) {
            a = a + "1";
        }
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            a,
            "ALL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALL", "PAYED", "CANCELLED", "RESERVED"})
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_ValidCategory_returns200(String category) throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Testing",
            category
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidCategory_returns422() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Hallo",
            "ALLL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_DatabaseNotFilledInvalidEmail_returns422() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            null,
            "Hallo",
            "ALL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isUnprocessableEntity());
    }
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_ValidInput_returns200_andTicketsDetached() throws Exception {
        ApplicationUser user = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Foo")
                .withLastName("Bar")
                .withEmail("user@example.com")
                .withPassword("pw")
                .build()
        );

        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(300f)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.TICKET)
                .build()
        );

        Venue venue = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Hall")
                .withStreet("Street")
                .withCity("City")
                .withZipCode("12345")
                .withCountry("Austria")
                .build()
        );
        Event event = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Gig")
                .withCategory(Category.CONCERT)
                .withDescription("Desc")
                .withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );
        Floorplan fp = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan()
                .withName("FP")
                .build()
        );
        Performance perf = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withEvent(event)
                .withVenue(venue)
                .withFloorplan(fp)
                .withStartDate(LocalDateTime.now().plusDays(2))
                .withEndDate(LocalDateTime.now().plusDays(4))
                .withEconomicalPrice(100L)
                .withStandardPrice(200L)
                .withStandingPrice(50L)
                .withVipPrice(500L)
                .withSaleFigures(0L)
                .build()
        );
        Seat seatA = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1)
                .withColNr(1)
                .build()
        );
        Seat seatB = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1)
                .withColNr(2)
                .build()
        );
        Ticket ticket1 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user)
                .withOrder(order)
                .withPerformance(perf)
                .withSeat(seatA)
                .withPrice(200L)
                .withPaymentStatus(PaymentStatus.RESERVED)
                .build()
        );
        Ticket ticket2 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user)
                .withOrder(order)
                .withPerformance(perf)
                .withSeat(seatB)
                .withPrice(200L)
                .withPaymentStatus(PaymentStatus.RESERVED)
                .build()
        );

        List<Long> toCancel = List.of(ticket1.getId());
        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", order.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toCancel)))
            .andExpect(status().isOk());

        Ticket reloaded2 = ticketRepository.findById(ticket2.getId()).orElseThrow();

        assertEquals(order.getId(), reloaded2.getOrder().getId(), "ticket2 should still belong to the order");
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_InvalidOrderId_returns422() throws Exception {
        List<Long> someIds = List.of(1L, 2L);

        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", -99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(someIds)))
            .andExpect(status().isUnprocessableEntity());
    }


    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_InvalidTicketIds_returns422() throws Exception {
        ApplicationUser user = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("X")
                .withLastName("Y")
                .withEmail("user@example.com")
                .withPassword("pw")
                .build()
        );
        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(0f)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .build()
        );

        List<Long> bogusIds = List.of(42L, 43L);
        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", order.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bogusIds)))
            .andExpect(status().isUnprocessableEntity());
    }

}
