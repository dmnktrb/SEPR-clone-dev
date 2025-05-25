package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Rollback(true)
@Transactional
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
    private VenueRepository venueRepository;
    @Autowired
    private FloorplanRepository floorplanRepository;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private OrderRepository orderRepository;

    private Ticket ticket1, ticket2, ticket3, ticket4, ticket5;

    @BeforeEach
    void setupData() {
        applicationUserRepository.deleteAll();
        ticketRepository.deleteAll();
        orderRepository.deleteAll();
        performanceRepository.deleteAll();
        eventRepository.deleteAll();
        seatRepository.deleteAll();
        venueRepository.deleteAll();
        floorplanRepository.deleteAll();

        // single test user
        ApplicationUser user = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
                .build()
        );

        // Create 5 events
        Event[] events = new Event[5];
        for (int i = 0; i < 5; i++) {
            events[i] = eventRepository.save(
                Event.EventBuilder.anEvent()
                    .withName("Rock Concert" + (i + 1))
                    .withCategory(Category.CONCERT)
                    .withDescription("Look")
                    .withImage(null)
                    .withStartDate(LocalDate.now())
                    .withEndDate(LocalDate.now())
                    .build()
            );
        }

        // Venue and floorplan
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

        // 5 performances
        Performance[] perfs = new Performance[5];
        for (int i = 0; i < 5; i++) {
            perfs[i] = performanceRepository.save(
                Performance.PerformanceBuilder.aPerformance()
                    .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                    .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                    .withEvent(events[i])
                    .withVenue(venue)
                    .withFloorplan(floorplan)
                    .withSaleFigures(222L)
                    .withEconomicalPrice(3000L)
                    .withStandardPrice(1000L)
                    .withStandingPrice(100L)
                    .withVipPrice(10000L)
                    .build()
            );
        }

        // 5 orders
        Order[] orders = new Order[5];
        for (int i = 0; i < 5; i++) {
            orders[i] = orderRepository.save(
                Order.OrderBuilder.anOrder()
                    .withUser(user)
                    .withPrice(150.0f)
                    .withOrderDate(LocalDateTime.now().plusDays(i))
                    .withOrderType(OrderType.MERCH)
                    .build()
            );
        }

        // Single seat
        Seat seat = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(floorplan)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1)
                .withColNr(1)
                .build()
        );

        Seat secondSeat = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(floorplan)
                .withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1)
                .withColNr(2)
                .build()
        );

        // 5 tickets
        ticket1 = ticketRepository.save(createTicket(user, perfs[0], orders[0], seat, PaymentStatus.PAYED, 2000L));
        ticket2 = ticketRepository.save(createTicket(user, perfs[1], orders[1], seat, PaymentStatus.RESERVED, 200L));
        ticket3 = ticketRepository.save(createTicket(user, perfs[2], orders[2], seat, PaymentStatus.CANCELLED, 1000L));
        ticket4 = ticketRepository.save(createTicket(user, perfs[3], orders[3], seat, PaymentStatus.RESERVED, 8000L));
        ticket5 = ticketRepository.save(createTicket(user, perfs[4], orders[4], seat, PaymentStatus.CANCELLED, 3000L));
    }

    private Ticket createTicket(ApplicationUser user,
                                Performance perf,
                                Order order,
                                Seat seat,
                                PaymentStatus status,
                                long price) {
        return Ticket.TicketBuilder.aTicket()
            .withUser(user)
            .withPerformance(perf)
            .withOrder(order)
            .withSeat(seat)
            .withPaymentStatus(status)
            .withPrice(price)
            .withUuid(UUID.randomUUID())
            .build();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_noTicketsFound_returnsEmptyList200() throws Exception {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@example.com", "No such event", "ALL");

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
            .andDo(result -> {
                System.out.println(">>> RESPONSE: " + result.getResponse().getContentAsString());
                System.out.println(ticket.getPrice());
            })
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket.getPerformance().getEvent().getName()))
            .andExpect(jsonPath(
                "$[0].performanceDate",
                startsWith(ticket.getPerformance().getStartDate()
                    .toLocalDate()
                    .toString())
            ))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket.getPaymentStatus().toString()));


    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    @Transactional
    void searchTickets_validDatabase_returnsExpectedResults() throws Exception {
        // ALL
        SearchMyTicketsDto all = new SearchMyTicketsDto("user@example.com", "", "ALL");
        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(all)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(5));

        // PAYED
        SearchMyTicketsDto payed = new SearchMyTicketsDto("user@example.com", "", "PAYED");
        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payed)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALL", "PAYED", "CANCELLED", "RESERVED"})
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_ValidCategory_returns200(String category) throws Exception {
        SearchMyTicketsDto dto = new SearchMyTicketsDto("user@example.com", "Test", category);
        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_ValidInput_returns200_andTicketsDetached() throws Exception {
        // reuse the single user from setupData:
        ApplicationUser user = applicationUserRepository.findAll().get(0);

        // create an order for that user
        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(300f)
                .withOrderDate(LocalDateTime.now().plusDays(2))
                .withOrderType(OrderType.TICKET)
                .build()
        );

        // build venue, event, floorplan, performance, seats, tickets exactly as before...
        Venue v = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Hall").withStreet("Street")
                .withCity("City").withZipCode("12345")
                .withCountry("Austria").build()
        );
        Floorplan fp = floorplanRepository.save(
            Floorplan.FloorplanBuilder.aFloorplan().withName("FP").build()
        );
        Event e = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Gig").withCategory(Category.CONCERT)
                .withDescription("Desc").withImage(null)
                .withStartDate(LocalDate.now())
                .withEndDate(LocalDate.now())
                .build()
        );
        Performance perf = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withEvent(e).withVenue(v).withFloorplan(fp)
                .withStartDate(LocalDateTime.now().plusDays(2))
                .withEndDate(LocalDateTime.now().plusDays(4))
                .withEconomicalPrice(100L).withStandardPrice(200L)
                .withStandingPrice(50L).withVipPrice(500L)
                .withSaleFigures(0L)
                .build()
        );
        Seat seatA = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp).withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1).withColNr(1).build()
        );
        Seat seatB = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withFloorplan(fp).withSeatCategory(SeatCategory.STANDARD)
                .withRowNr(1).withColNr(2).build()
        );

        Ticket t1 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user).withOrder(order)
                .withPerformance(perf).withSeat(seatA)
                .withPrice(200L).withPaymentStatus(PaymentStatus.RESERVED)
                .build()
        );
        Ticket t2 = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user).withOrder(order)
                .withPerformance(perf).withSeat(seatB)
                .withPrice(200L).withPaymentStatus(PaymentStatus.RESERVED)
                .build()
        );

        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", order.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(t1.getId()))))
            .andExpect(status().isOk());

        // the second ticket must still be attached:
        Ticket reloaded2 = ticketRepository.findById(t2.getId()).orElseThrow();
        assertEquals(order.getId(), reloaded2.getOrder().getId());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_InvalidOrderId_returns422() throws Exception {
        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", -99L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(1L, 2L))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void cancelTickets_InvalidTicketIds_returns422() throws Exception {
        // reuse the same single user
        ApplicationUser user = applicationUserRepository.findAll().get(0);

        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(user)
                .withPrice(0f)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.MERCH)
                .build()
        );

        mockMvc.perform(put("/api/v1/tickets/cancelTicketsBasedOnId/{orderId}", order.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(42L, 43L))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createPaidTicket_withValidPurchaseTicketDto_createsCorrectTickets() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            2,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false
        );

        long countBefore = ticketRepository.count();

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toPurchase)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuids").isArray())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        PurchaseTicketResponseDto response = objectMapper.readValue(jsonResponse, PurchaseTicketResponseDto.class);

        List<UUID> uuids = response.uuids();

        long countAfter = ticketRepository.count();

        assertAll(
            () -> assertEquals(1,uuids.size()),
            () -> assertTrue(countBefore < countAfter)
        );
    }

    @Test
    public void createPaidTicket_withNotValidUser_throws403() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("invalid", "pw")
        );

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            2,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false
        );

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toPurchase)))
            .andExpect(status().isForbidden())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createPaidTicket_withNotValidPurchaseTicketDto_throws400() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            2,
            true
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            13L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false
        );

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toPurchase)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createPaidTicket_withNotValidSeat_throws404() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            -2,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false
        );

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toPurchase)))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createReservedTicket_withValidReserveTicketDto_createsReservedTicket() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            2,
            true
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(
            List.of(createTicketDto)
        );

        long countBefore = ticketRepository.count();

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/reserve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toReserve)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuids").isArray())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        PurchaseTicketResponseDto response = objectMapper.readValue(jsonResponse, PurchaseTicketResponseDto.class);

        List<UUID> uuids = response.uuids();

        long countAfter = ticketRepository.count();

        assertAll(
            () -> assertEquals(1,uuids.size()),
            () -> assertTrue(countBefore < countAfter)
        );
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createReservedTicket_withNotValidReserveTicketDto_throws400() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            2,
            false
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(
            List.of(createTicketDto)
        );

        long countBefore = ticketRepository.count();

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/reserve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toReserve)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createReservedTicket_withNotValidSeat_throws403() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            -2,
            false
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(
            List.of(createTicketDto)
        );

        long countBefore = ticketRepository.count();

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/reserve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toReserve)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createReservedTicket_forAlreadyReservedSeat_throws403() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();


        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            false
        );

        ReserveTicketDto toReserve = new ReserveTicketDto(
            List.of(createTicketDto)
        );

        long countBefore = ticketRepository.count();

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/reserve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toReserve)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    public void createPaidTicket_forAlreadyReservedSeat_throwsValidationException() throws Exception {
        Performance p = performanceRepository.findByEvent(eventRepository.getEventByName("Rock Concert1")).getFirst();

        CreateTicketDto createTicketDto = new CreateTicketDto(
            p.getId(),
            true,
            1,
            1,
            false
        );

        PaymentCardForPaymentDto paymentCardForPaymentDto = new PaymentCardForPaymentDto(
            "Test Test",
            5555555555554444L,
            123L,
            LocalDate.now().plusYears(2)
        );

        PurchaseTicketDto toPurchase = new PurchaseTicketDto(
            List.of(createTicketDto),
            paymentCardForPaymentDto,
            false
        );

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/tickets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(toPurchase)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }
    }

    @Test
    @WithMockUser
    void purchaseReserved_validOrder_updatesStatusAndReturnsUuid() throws Exception {
        applicationUserRepository.deleteAll();
        orderRepository.deleteAll();
        ticketRepository.deleteAll();
        performanceRepository.deleteAll();

        Event event = eventRepository.save(
            Event.EventBuilder.anEvent()
                .withName("Rock Concert")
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



        Performance performance = performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now())
                .withEndDate(LocalDateTime.now())
                .withEvent(event)
                .withVenue(venue)
                .withSaleFigures(222L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
                .build()
        );
        Order order = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now())
                .withOrderType(OrderType.TICKET)
                .withPrice(123.45f)
                .build()
        );

        Seat seat = seatRepository.save(
            Seat.SeatBuilder.aSeat()
                .withRowNr(1)
                .withColNr(1)
                .withSeatCategory(SeatCategory.STANDARD)
                .withFloorplan(floorplan)
                .build()
        );

        Ticket ticket = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(applicationUser)
                .withPerformance(performance)
                .withSeat(seat)
                .withOrder(order)
                .withPaymentStatus(PaymentStatus.RESERVED)
                .withPrice(1234L)
                .build()
        );

        mockMvc.perform(put("/api/v1/tickets/buy/reserved/{orderId}", order.getId())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.uuids", Matchers.hasSize(1)))
            .andExpect(jsonPath("$.uuids[0]").value(ticket.getUuid().toString()));

        Ticket updated = ticketRepository.findById(ticket.getId()).get();
        assertThat(updated.getPaymentStatus()).isEqualTo(PaymentStatus.PAYED);
    }

    @Test
    @WithMockUser
    void purchaseReserved_noTickets_returnsEmptyUuidList() throws Exception {
        mockMvc.perform(put("/api/v1/tickets/buy/reserved/{orderId}", 9999L)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuids", Matchers.hasSize(0)));
    }

    @Test
    @WithMockUser
    void purchaseReserved_negativeOrderId_returns422() throws Exception {
        mockMvc.perform(put("/api/v1/tickets/buy/reserved/{orderId}", -1)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnprocessableEntity());
    }


}
