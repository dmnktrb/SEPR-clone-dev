package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.rowset.serial.SerialBlob;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

    /*
    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_noTicketsFound_returnsEmptyList200() throws Exception {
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
    void searchTickets_ValidInput_returns200() throws Exception {
        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            "user@example.com",
            "Rock Concert",
            "ALL"
        );

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Lorem")
                .withLastName("Ipsum")
                .withEmail("user@example.com")
                .withPassword("123")
                .build()
        );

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

        Order testOrder = orderRepository.save(
            Order.OrderBuilder.anOrder()
                .withPrice(150.0f)
                .withUser(applicationUser)
                .withOrderDate(LocalDateTime.now())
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

        Ticket ticket = Ticket.TicketBuilder.aTicket()
            .withUser(applicationUser)
            .withPerformance(performance)
            .withPrice(2000L)
            .withPaymentStatus(PaymentStatus.PAYED)
            .withOrder(testOrder)
            .withSeat(seat)
            .build();

        ticketRepository.save(ticket);

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andDo(result -> {
                System.out.println(">>> RESPONSE: " + result.getResponse().getContentAsString());
                System.out.println(ticket.getPrice());
            })
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].order[0].price").value(ticket.getPrice()))
            .andExpect(jsonPath("$[0].order[0].seatCategory").value(ticket.getSeat().getSeatCategory().toString()))
            .andExpect(jsonPath("$[0].totalPriceOrder").value(ticket.getOrder().getPrice()))
            .andExpect(jsonPath("$[0].eventName").value(ticket.getPerformance().getEvent().getName()))
            .andExpect(jsonPath("$[0].performanceDate").value(ticket.getPerformance().getStartDate().toString()))
            .andExpect(jsonPath("$[0].paymentStatusEnum").value(ticket.getPaymentStatus().toString()));


    }


    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_InvalidInput_returns422() throws Exception {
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
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void searchTickets_InvalidCategory_returns200() throws Exception {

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
    void searchTickets_InvalidEmail_returns200() throws Exception {

        SearchMyTicketsDto searchDto = new SearchMyTicketsDto(
            null,
            "Hallo",
            "ALL"
        );

        mockMvc.perform(post("/api/v1/tickets/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDto)))
            .andExpect(status().isUnprocessableEntity());
    }*/


}
