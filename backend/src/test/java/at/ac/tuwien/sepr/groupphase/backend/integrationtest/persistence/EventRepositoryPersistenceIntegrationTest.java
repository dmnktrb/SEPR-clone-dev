package at.ac.tuwien.sepr.groupphase.backend.integrationtest.persistence;
import static org.assertj.core.api.Assertions.assertThat;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.EventEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;
import at.ac.tuwien.sepr.groupphase.backend.entity.*;
import at.ac.tuwien.sepr.groupphase.backend.repository.*;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.*;
import static at.ac.tuwien.sepr.groupphase.backend.type.Category.FESTIVAL;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
public class EventRepositoryPersistenceIntegrationTest {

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


    @Test
    @Transactional
    void testFindTop10ByMonthAndOptionalCategory_returnsCorrectTop10ConcertsInMay() {

        List<EventSalesProjection> top10 = eventRepository.findTop10ByMonthAndOptionalCategory("05", "Concert");

        assertThat(top10).hasSize(10);


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getId()).isEqualTo(event11.getId()),
            () -> assertThat(top10.get(1).getId()).isEqualTo(event10.getId()),
            () -> assertThat(top10.get(2).getId()).isEqualTo(event9.getId()),
            () -> assertThat(top10.get(3).getId()).isEqualTo(event8.getId()),
            () -> assertThat(top10.get(4).getId()).isEqualTo(event7.getId()),
            () -> assertThat(top10.get(5).getId()).isEqualTo(event6.getId()),
            () -> assertThat(top10.get(6).getId()).isEqualTo(event5.getId()),
            () -> assertThat(top10.get(7).getId()).isEqualTo(event4.getId()),
            () -> assertThat(top10.get(8).getId()).isEqualTo(event3.getId()),
            () -> assertThat(top10.get(9).getId()).isEqualTo(event2.getId())
        );


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getName()).isEqualTo(event11.getName()),
            () -> assertThat(top10.get(1).getName()).isEqualTo(event10.getName()),
            () -> assertThat(top10.get(2).getName()).isEqualTo(event9.getName()),
            () -> assertThat(top10.get(3).getName()).isEqualTo(event8.getName()),
            () -> assertThat(top10.get(4).getName()).isEqualTo(event7.getName()),
            () -> assertThat(top10.get(5).getName()).isEqualTo(event6.getName()),
            () -> assertThat(top10.get(6).getName()).isEqualTo(event5.getName()),
            () -> assertThat(top10.get(7).getName()).isEqualTo(event4.getName()),
            () -> assertThat(top10.get(8).getName()).isEqualTo(event3.getName()),
            () -> assertThat(top10.get(9).getName()).isEqualTo(event2.getName())
        );


    }


    @Test
    @Transactional
    void testFindTop10ByMonthAndOptionalCategory_returnsCorrectTop10FestivalsInMay() {

        List<EventSalesProjection> top10 = eventRepository.findTop10ByMonthAndOptionalCategory("05", "Festival");

        assertThat(top10).hasSize(10);


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getId()).isEqualTo(event44.getId()),
            () -> assertThat(top10.get(1).getId()).isEqualTo(event43.getId()),
            () -> assertThat(top10.get(2).getId()).isEqualTo(event42.getId()),
            () -> assertThat(top10.get(3).getId()).isEqualTo(event41.getId()),
            () -> assertThat(top10.get(4).getId()).isEqualTo(event40.getId()),
            () -> assertThat(top10.get(5).getId()).isEqualTo(event39.getId()),
            () -> assertThat(top10.get(6).getId()).isEqualTo(event38.getId()),
            () -> assertThat(top10.get(7).getId()).isEqualTo(event37.getId()),
            () -> assertThat(top10.get(8).getId()).isEqualTo(event36.getId()),
            () -> assertThat(top10.get(9).getId()).isEqualTo(event35.getId())
        );


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getName()).isEqualTo(event44.getName()),
            () -> assertThat(top10.get(1).getName()).isEqualTo(event43.getName()),
            () -> assertThat(top10.get(2).getName()).isEqualTo(event42.getName()),
            () -> assertThat(top10.get(3).getName()).isEqualTo(event41.getName()),
            () -> assertThat(top10.get(4).getName()).isEqualTo(event40.getName()),
            () -> assertThat(top10.get(5).getName()).isEqualTo(event39.getName()),
            () -> assertThat(top10.get(6).getName()).isEqualTo(event38.getName()),
            () -> assertThat(top10.get(7).getName()).isEqualTo(event37.getName()),
            () -> assertThat(top10.get(8).getName()).isEqualTo(event36.getName()),
            () -> assertThat(top10.get(9).getName()).isEqualTo(event35.getName())
        );
    }

    @Test
    @Transactional
    void testFindTop10ByMonthAndOptionalCategory_returnsCorrectTop10OperasInMay() {

        List<EventSalesProjection> top10 = eventRepository.findTop10ByMonthAndOptionalCategory("05", "Opera");

        assertThat(top10).hasSize(10);


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getId()).isEqualTo(event33.getId()),
            () -> assertThat(top10.get(1).getId()).isEqualTo(event32.getId()),
            () -> assertThat(top10.get(2).getId()).isEqualTo(event31.getId()),
            () -> assertThat(top10.get(3).getId()).isEqualTo(event30.getId()),
            () -> assertThat(top10.get(4).getId()).isEqualTo(event29.getId()),
            () -> assertThat(top10.get(5).getId()).isEqualTo(event28.getId()),
            () -> assertThat(top10.get(6).getId()).isEqualTo(event27.getId()),
            () -> assertThat(top10.get(7).getId()).isEqualTo(event26.getId()),
            () -> assertThat(top10.get(8).getId()).isEqualTo(event25.getId()),
            () -> assertThat(top10.get(9).getId()).isEqualTo(event24.getId())
        );


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getName()).isEqualTo(event33.getName()),
            () -> assertThat(top10.get(1).getName()).isEqualTo(event32.getName()),
            () -> assertThat(top10.get(2).getName()).isEqualTo(event31.getName()),
            () -> assertThat(top10.get(3).getName()).isEqualTo(event30.getName()),
            () -> assertThat(top10.get(4).getName()).isEqualTo(event29.getName()),
            () -> assertThat(top10.get(5).getName()).isEqualTo(event28.getName()),
            () -> assertThat(top10.get(6).getName()).isEqualTo(event27.getName()),
            () -> assertThat(top10.get(7).getName()).isEqualTo(event26.getName()),
            () -> assertThat(top10.get(8).getName()).isEqualTo(event25.getName()),
            () -> assertThat(top10.get(9).getName()).isEqualTo(event24.getName())
        );

    }


    @Test
    @Transactional
    void testFindTop10ByMonthAndOptionalCategory_returnsCorrectTop10TheatersInMay() {

        List<EventSalesProjection> top10 = eventRepository.findTop10ByMonthAndOptionalCategory("05", "Theater");

        assertThat(top10).hasSize(10);


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getId()).isEqualTo(event22.getId()),
            () -> assertThat(top10.get(1).getId()).isEqualTo(event21.getId()),
            () -> assertThat(top10.get(2).getId()).isEqualTo(event20.getId()),
            () -> assertThat(top10.get(3).getId()).isEqualTo(event19.getId()),
            () -> assertThat(top10.get(4).getId()).isEqualTo(event18.getId()),
            () -> assertThat(top10.get(5).getId()).isEqualTo(event17.getId()),
            () -> assertThat(top10.get(6).getId()).isEqualTo(event16.getId()),
            () -> assertThat(top10.get(7).getId()).isEqualTo(event15.getId()),
            () -> assertThat(top10.get(8).getId()).isEqualTo(event14.getId()),
            () -> assertThat(top10.get(9).getId()).isEqualTo(event13.getId())
        );


        Assertions.assertAll(
            () -> assertThat(top10.get(0).getName()).isEqualTo(event22.getName()),
            () -> assertThat(top10.get(1).getName()).isEqualTo(event21.getName()),
            () -> assertThat(top10.get(2).getName()).isEqualTo(event20.getName()),
            () -> assertThat(top10.get(3).getName()).isEqualTo(event19.getName()),
            () -> assertThat(top10.get(4).getName()).isEqualTo(event18.getName()),
            () -> assertThat(top10.get(5).getName()).isEqualTo(event17.getName()),
            () -> assertThat(top10.get(6).getName()).isEqualTo(event16.getName()),
            () -> assertThat(top10.get(7).getName()).isEqualTo(event15.getName()),
            () -> assertThat(top10.get(8).getName()).isEqualTo(event14.getName()),
            () -> assertThat(top10.get(9).getName()).isEqualTo(event13.getName())
        );

    }
}
