package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.EventEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.*;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class EventEndpointIntegrationTest2 {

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

    @Autowired
    private EventEndpoint endpoint;


    private final static String EVENT_NAME = "EventName";

    //events with category = CONCERT
    private Event event1;
    private Event event2;
    private Event event3;
    private Event event4;
    private Event event5;
    private Event event6;
    private Event event7;
    private Event event8;
    private Event event9;
    private Event event10;
    private Event event11;

    //events with category = THEATER
    private Event event12;
    private Event event13;
    private Event event14;
    private Event event15;
    private Event event16;
    private Event event17;
    private Event event18;
    private Event event19;
    private Event event20;
    private Event event21;
    private Event event22;

    //events with category = OPERA
    private Event event23;
    private Event event24;
    private Event event25;
    private Event event26;
    private Event event27;
    private Event event28;
    private Event event29;
    private Event event30;
    private Event event31;
    private Event event32;
    private Event event33;

    //events with category = FESTIVAL
    private Event event34;
    private Event event35;
    private Event event36;
    private Event event37;
    private Event event38;
    private Event event39;
    private Event event40;
    private Event event41;
    private Event event42;
    private Event event43;
    private Event event44;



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

        //events with category = CONCERT
        this.event1 = eventRepository.save(Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A1")
            .build());
        this.event2 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A2")
            .build());
        this.event3 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A3")
            .build());
        this.event4 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A4")
            .build());
        this.event5 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A5")
            .build());
        this.event6 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A6")
            .build());
        this.event7 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A7")
            .build());
        this.event8 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A8")
            .build());
        this.event9 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A9")
            .build());
        this.event10 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A10")
            .build());
        this.event11 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"A11")
            .build());
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event1)
                .withVenue(venue)
                .withSaleFigures(1L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event2)
                .withVenue(venue)
                .withSaleFigures(6000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event3)
                .withVenue(venue)
                .withSaleFigures(7000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event4)
                .withVenue(venue)
                .withSaleFigures(8000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event5)
                .withVenue(venue)
                .withSaleFigures(9000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event6)
                .withVenue(venue)
                .withSaleFigures(10000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event7)
                .withVenue(venue)
                .withSaleFigures(11000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event8)
                .withVenue(venue)
                .withSaleFigures(12000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event9)
                .withVenue(venue)
                .withSaleFigures(13000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event10)
                .withVenue(venue)
                .withSaleFigures(17000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event11)
                .withVenue(venue)
                .withSaleFigures(99000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );


        //events with category = THEATER
        event12 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B12")
            .build());
        event13 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B13")
            .build());
        event14 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B14")
            .build());
        event15 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B15")
            .build());
        event16 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B16")
            .build());
        event17 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B17")
            .build());
        event18 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B18")
            .build());
        event19 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B19")
            .build());
        event20 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B20")
            .build());
        event21 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B21")
            .build());
        event22 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(THEATER)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"B22")
            .build());
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event12)
                .withVenue(venue)
                .withSaleFigures(4000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event13)
                .withVenue(venue)
                .withSaleFigures(5000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event14)
                .withVenue(venue)
                .withSaleFigures(6000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event15)
                .withVenue(venue)
                .withSaleFigures(7000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event16)
                .withVenue(venue)
                .withSaleFigures(8000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event17)
                .withVenue(venue)
                .withSaleFigures(9000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event18)
                .withVenue(venue)
                .withSaleFigures(10000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event19)
                .withVenue(venue)
                .withSaleFigures(11000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event20)
                .withVenue(venue)
                .withSaleFigures(12000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event21)
                .withVenue(venue)
                .withSaleFigures(13000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event22)
                .withVenue(venue)
                .withSaleFigures(100000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );


        //events with category = OPERA
        event23 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C23")
            .build());
        event24 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C24")
            .build());
        event25 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C25")
            .build());
        event26 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C26")
            .build());
        event27 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C27")
            .build());
        event28 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C28")
            .build());
        event29 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C29")
            .build());
        event30 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C30")
            .build());
        event31 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C31")
            .build());
        event32 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"32")
            .build());
        event33 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(OPERA)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"C33")
            .build());
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event23)
                .withVenue(venue)
                .withSaleFigures(4000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event24)
                .withVenue(venue)
                .withSaleFigures(5000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event25)
                .withVenue(venue)
                .withSaleFigures(6000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event26)
                .withVenue(venue)
                .withSaleFigures(7000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event27)
                .withVenue(venue)
                .withSaleFigures(8000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event28)
                .withVenue(venue)
                .withSaleFigures(9000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event29)
                .withVenue(venue)
                .withSaleFigures(10000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event30)
                .withVenue(venue)
                .withSaleFigures(11000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event31)
                .withVenue(venue)
                .withSaleFigures(12000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event32)
                .withVenue(venue)
                .withSaleFigures(13000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event33)
                .withVenue(venue)
                .withSaleFigures(100001L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );




        //events with category = FESTIVAL
        event34 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D34")
            .build());
        event35 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D35")
            .build());
        event36 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D36")
            .build());
        event37 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D37")
            .build());
        event38 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D38")
            .build());
        event39 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D39")
            .build());
        event40 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D40")
            .build());
        event41 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D41")
            .build());
        event42 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D42")
            .build());
        event43 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D43")
            .build());
        event44 = eventRepository.save( Event.EventBuilder.anEvent()
            .withCategory(FESTIVAL)
            .withDescription("Example Description")
            .withStartDate(LocalDate.of(2025, 5, 1))
            .withEndDate(LocalDate.of(2025, 5, 1))
            .withName(EVENT_NAME+"D44")
            .build());
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event33)
                .withVenue(venue)
                .withSaleFigures(4000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event34)
                .withVenue(venue)
                .withSaleFigures(4000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event35)
                .withVenue(venue)
                .withSaleFigures(5000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event36)
                .withVenue(venue)
                .withSaleFigures(999992L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event37)
                .withVenue(venue)
                .withSaleFigures(999993L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event38)
                .withVenue(venue)
                .withSaleFigures(999994L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event39)
                .withVenue(venue)
                .withSaleFigures(999995L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event40)
                .withVenue(venue)
                .withSaleFigures(999996L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event41)
                .withVenue(venue)
                .withSaleFigures(999997L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event42)
                .withVenue(venue)
                .withSaleFigures(999998L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event43)
                .withVenue(venue)
                .withSaleFigures(999999L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );
        performanceRepository.save(
            Performance.PerformanceBuilder.aPerformance()
                .withStartDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEndDate(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS))
                .withEvent(event44)
                .withVenue(venue)
                .withSaleFigures(1000000L)
                .withEconomicalPrice(3000L)
                .withStandardPrice(1000L)
                .withStandingPrice(100L)
                .withVipPrice(10000L)
                .withFloorplan(floorplan)
                .build()
        );


    }

    @ParameterizedTest
    @ValueSource(strings = {"All", "Concert", "Theater", "Opera", "Festival"})
    public void getTop10EventsByMonthAndCategory(String category) throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", category, "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)));

    }

    @Test
    public void getTop10EventsByMonthAndCategoryAll() throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", "All", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)))
            .andExpect(jsonPath("$.eventIds[0]").value(event44.getId()))
            .andExpect(jsonPath("$.eventIds[1]").value(event43.getId()))
            .andExpect(jsonPath("$.eventIds[2]").value(event42.getId()))
            .andExpect(jsonPath("$.eventIds[3]").value(event41.getId()))
            .andExpect(jsonPath("$.eventIds[4]").value(event40.getId()))
            .andExpect(jsonPath("$.eventIds[5]").value(event39.getId()))
            .andExpect(jsonPath("$.eventIds[6]").value(event38.getId()))
            .andExpect(jsonPath("$.eventIds[7]").value(event37.getId()))
            .andExpect(jsonPath("$.eventIds[8]").value(event36.getId()))
            .andExpect(jsonPath("$.eventIds[9]").value(event33.getId()))

            .andExpect(jsonPath("$.imageUrls[0]").value(event44.getImage()))
            .andExpect(jsonPath("$.imageUrls[1]").value(event43.getImage()))
            .andExpect(jsonPath("$.imageUrls[2]").value(event42.getImage()))
            .andExpect(jsonPath("$.imageUrls[3]").value(event41.getImage()))
            .andExpect(jsonPath("$.imageUrls[4]").value(event40.getImage()))
            .andExpect(jsonPath("$.imageUrls[5]").value(event39.getImage()))
            .andExpect(jsonPath("$.imageUrls[6]").value(event38.getImage()))
            .andExpect(jsonPath("$.imageUrls[7]").value(event37.getImage()))
            .andExpect(jsonPath("$.imageUrls[8]").value(event36.getImage()))
            .andExpect(jsonPath("$.imageUrls[9]").value(event33.getImage()))


            .andExpect(jsonPath("$.titles[0]").value(event44.getName()))
            .andExpect(jsonPath("$.titles[1]").value(event43.getName()))
            .andExpect(jsonPath("$.titles[2]").value(event42.getName()))
            .andExpect(jsonPath("$.titles[3]").value(event41.getName()))
            .andExpect(jsonPath("$.titles[4]").value(event40.getName()))
            .andExpect(jsonPath("$.titles[5]").value(event39.getName()))
            .andExpect(jsonPath("$.titles[6]").value(event38.getName()))
            .andExpect(jsonPath("$.titles[7]").value(event37.getName()))
            .andExpect(jsonPath("$.titles[8]").value(event36.getName()))
            .andExpect(jsonPath("$.titles[9]").value(event33.getName()));
    }


    @Test
    public void getTop10EventsByMonthAndCategoryConcert() throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", "Concert", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)))
            .andExpect(jsonPath("$.eventIds[0]").value(event11.getId()))
            .andExpect(jsonPath("$.eventIds[1]").value(event10.getId()))
            .andExpect(jsonPath("$.eventIds[2]").value(event9.getId()))
            .andExpect(jsonPath("$.eventIds[3]").value(event8.getId()))
            .andExpect(jsonPath("$.eventIds[4]").value(event7.getId()))
            .andExpect(jsonPath("$.eventIds[5]").value(event6.getId()))
            .andExpect(jsonPath("$.eventIds[6]").value(event5.getId()))
            .andExpect(jsonPath("$.eventIds[7]").value(event4.getId()))
            .andExpect(jsonPath("$.eventIds[8]").value(event3.getId()))
            .andExpect(jsonPath("$.eventIds[9]").value(event2.getId()))

            .andExpect(jsonPath("$.imageUrls[0]").value(event11.getImage()))
            .andExpect(jsonPath("$.imageUrls[1]").value(event10.getImage()))
            .andExpect(jsonPath("$.imageUrls[2]").value(event9.getImage()))
            .andExpect(jsonPath("$.imageUrls[3]").value(event8.getImage()))
            .andExpect(jsonPath("$.imageUrls[4]").value(event7.getImage()))
            .andExpect(jsonPath("$.imageUrls[5]").value(event6.getImage()))
            .andExpect(jsonPath("$.imageUrls[6]").value(event5.getImage()))
            .andExpect(jsonPath("$.imageUrls[7]").value(event4.getImage()))
            .andExpect(jsonPath("$.imageUrls[8]").value(event3.getImage()))
            .andExpect(jsonPath("$.imageUrls[9]").value(event2.getImage()))

            .andExpect(jsonPath("$.titles[0]").value(event11.getName()))
            .andExpect(jsonPath("$.titles[1]").value(event10.getName()))
            .andExpect(jsonPath("$.titles[2]").value(event9.getName()))
            .andExpect(jsonPath("$.titles[3]").value(event8.getName()))
            .andExpect(jsonPath("$.titles[4]").value(event7.getName()))
            .andExpect(jsonPath("$.titles[5]").value(event6.getName()))
            .andExpect(jsonPath("$.titles[6]").value(event5.getName()))
            .andExpect(jsonPath("$.titles[7]").value(event4.getName()))
            .andExpect(jsonPath("$.titles[8]").value(event3.getName()))
            .andExpect(jsonPath("$.titles[9]").value(event2.getName()));
    }


    @Test
    public void getTop10EventsByMonthAndCategoryTheater() throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", "Theater", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)))
            .andExpect(jsonPath("$.eventIds[0]").value(event22.getId()))
            .andExpect(jsonPath("$.eventIds[1]").value(event21.getId()))
            .andExpect(jsonPath("$.eventIds[2]").value(event20.getId()))
            .andExpect(jsonPath("$.eventIds[3]").value(event19.getId()))
            .andExpect(jsonPath("$.eventIds[4]").value(event18.getId()))
            .andExpect(jsonPath("$.eventIds[5]").value(event17.getId()))
            .andExpect(jsonPath("$.eventIds[6]").value(event16.getId()))
            .andExpect(jsonPath("$.eventIds[7]").value(event15.getId()))
            .andExpect(jsonPath("$.eventIds[8]").value(event14.getId()))
            .andExpect(jsonPath("$.eventIds[9]").value(event13.getId()))

            .andExpect(jsonPath("$.imageUrls[0]").value(event22.getImage()))
            .andExpect(jsonPath("$.imageUrls[1]").value(event21.getImage()))
            .andExpect(jsonPath("$.imageUrls[2]").value(event20.getImage()))
            .andExpect(jsonPath("$.imageUrls[3]").value(event19.getImage()))
            .andExpect(jsonPath("$.imageUrls[4]").value(event18.getImage()))
            .andExpect(jsonPath("$.imageUrls[5]").value(event17.getImage()))
            .andExpect(jsonPath("$.imageUrls[6]").value(event16.getImage()))
            .andExpect(jsonPath("$.imageUrls[7]").value(event15.getImage()))
            .andExpect(jsonPath("$.imageUrls[8]").value(event14.getImage()))
            .andExpect(jsonPath("$.imageUrls[9]").value(event13.getImage()))

            .andExpect(jsonPath("$.titles[0]").value(event22.getName()))
            .andExpect(jsonPath("$.titles[1]").value(event21.getName()))
            .andExpect(jsonPath("$.titles[2]").value(event20.getName()))
            .andExpect(jsonPath("$.titles[3]").value(event19.getName()))
            .andExpect(jsonPath("$.titles[4]").value(event18.getName()))
            .andExpect(jsonPath("$.titles[5]").value(event17.getName()))
            .andExpect(jsonPath("$.titles[6]").value(event16.getName()))
            .andExpect(jsonPath("$.titles[7]").value(event15.getName()))
            .andExpect(jsonPath("$.titles[8]").value(event14.getName()))
            .andExpect(jsonPath("$.titles[9]").value(event13.getName()));
    }


    @Test
    public void getTop10EventsByMonthAndCategoryFestival() throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", "Festival", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)))
            .andExpect(jsonPath("$.eventIds[0]").value(event44.getId()))
            .andExpect(jsonPath("$.eventIds[1]").value(event43.getId()))
            .andExpect(jsonPath("$.eventIds[2]").value(event42.getId()))
            .andExpect(jsonPath("$.eventIds[3]").value(event41.getId()))
            .andExpect(jsonPath("$.eventIds[4]").value(event40.getId()))
            .andExpect(jsonPath("$.eventIds[5]").value(event39.getId()))
            .andExpect(jsonPath("$.eventIds[6]").value(event38.getId()))
            .andExpect(jsonPath("$.eventIds[7]").value(event37.getId()))
            .andExpect(jsonPath("$.eventIds[8]").value(event36.getId()))
            .andExpect(jsonPath("$.eventIds[9]").value(event35.getId()))

            .andExpect(jsonPath("$.imageUrls[0]").value(event44.getImage()))
            .andExpect(jsonPath("$.imageUrls[1]").value(event43.getImage()))
            .andExpect(jsonPath("$.imageUrls[2]").value(event42.getImage()))
            .andExpect(jsonPath("$.imageUrls[3]").value(event41.getImage()))
            .andExpect(jsonPath("$.imageUrls[4]").value(event40.getImage()))
            .andExpect(jsonPath("$.imageUrls[5]").value(event39.getImage()))
            .andExpect(jsonPath("$.imageUrls[6]").value(event38.getImage()))
            .andExpect(jsonPath("$.imageUrls[7]").value(event37.getImage()))
            .andExpect(jsonPath("$.imageUrls[8]").value(event36.getImage()))
            .andExpect(jsonPath("$.imageUrls[9]").value(event35.getImage()))


            .andExpect(jsonPath("$.titles[0]").value(event44.getName()))
            .andExpect(jsonPath("$.titles[1]").value(event43.getName()))
            .andExpect(jsonPath("$.titles[2]").value(event42.getName()))
            .andExpect(jsonPath("$.titles[3]").value(event41.getName()))
            .andExpect(jsonPath("$.titles[4]").value(event40.getName()))
            .andExpect(jsonPath("$.titles[5]").value(event39.getName()))
            .andExpect(jsonPath("$.titles[6]").value(event38.getName()))
            .andExpect(jsonPath("$.titles[7]").value(event37.getName()))
            .andExpect(jsonPath("$.titles[8]").value(event36.getName()))
            .andExpect(jsonPath("$.titles[9]").value(event35.getName()));
    }

    @Test
    public void getTop10EventsByMonthAndCategoryOpera() throws Exception {
        mockMvc.perform(get("/api/v1/events/top10/{category}/{month}", "Opera", "May"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.eventIds", hasSize(10)))
            .andExpect(jsonPath("$.titles", hasSize(10)))
            .andExpect(jsonPath("$.imageUrls", hasSize(10)))
            .andExpect(jsonPath("$.saleFigures", hasSize(10)))
            .andExpect(jsonPath("$.eventIds[0]").value(event33.getId()))
            .andExpect(jsonPath("$.eventIds[1]").value(event32.getId()))
            .andExpect(jsonPath("$.eventIds[2]").value(event31.getId()))
            .andExpect(jsonPath("$.eventIds[3]").value(event30.getId()))
            .andExpect(jsonPath("$.eventIds[4]").value(event29.getId()))
            .andExpect(jsonPath("$.eventIds[5]").value(event28.getId()))
            .andExpect(jsonPath("$.eventIds[6]").value(event27.getId()))
            .andExpect(jsonPath("$.eventIds[7]").value(event26.getId()))
            .andExpect(jsonPath("$.eventIds[8]").value(event25.getId()))
            .andExpect(jsonPath("$.eventIds[9]").value(event24.getId()))

            .andExpect(jsonPath("$.imageUrls[0]").value(event33.getImage()))
            .andExpect(jsonPath("$.imageUrls[1]").value(event32.getImage()))
            .andExpect(jsonPath("$.imageUrls[2]").value(event31.getImage()))
            .andExpect(jsonPath("$.imageUrls[3]").value(event30.getImage()))
            .andExpect(jsonPath("$.imageUrls[4]").value(event29.getImage()))
            .andExpect(jsonPath("$.imageUrls[5]").value(event28.getImage()))
            .andExpect(jsonPath("$.imageUrls[6]").value(event27.getImage()))
            .andExpect(jsonPath("$.imageUrls[7]").value(event26.getImage()))
            .andExpect(jsonPath("$.imageUrls[8]").value(event25.getImage()))
            .andExpect(jsonPath("$.imageUrls[9]").value(event24.getImage()))


            .andExpect(jsonPath("$.titles[0]").value(event33.getName()))
            .andExpect(jsonPath("$.titles[1]").value(event32.getName()))
            .andExpect(jsonPath("$.titles[2]").value(event31.getName()))
            .andExpect(jsonPath("$.titles[3]").value(event30.getName()))
            .andExpect(jsonPath("$.titles[4]").value(event29.getName()))
            .andExpect(jsonPath("$.titles[5]").value(event28.getName()))
            .andExpect(jsonPath("$.titles[6]").value(event27.getName()))
            .andExpect(jsonPath("$.titles[7]").value(event26.getName()))
            .andExpect(jsonPath("$.titles[8]").value(event25.getName()))
            .andExpect(jsonPath("$.titles[9]").value(event24.getName()));
    }
}
