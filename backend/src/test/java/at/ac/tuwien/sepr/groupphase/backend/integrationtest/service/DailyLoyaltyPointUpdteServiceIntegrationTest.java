package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DailyLoyaltyPointUpdateService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static at.ac.tuwien.sepr.groupphase.backend.type.Category.CONCERT;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class DailyLoyaltyPointUpdteServiceIntegrationTest {
    @Autowired
    private DailyLoyaltyPointUpdateService service;

    @Autowired
    private ApplicationUserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private FloorplanRepository floorplanRepository;

    @Autowired
    private PerformanceRepository performanceRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void shouldAddPointsToUserWithPayedTicket() {
        // Given
        ApplicationUser user = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("First")
            .withLastName("Last")
            .withEmail("test@emial.com")
            .withPassword("password")
            .withLoyaltyPoints(0)
            .build();

        user = userRepository.save(user);

        Venue venue = Venue.VenueBuilder.aVenue()
            .withName("Example")
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street 1")
            .withZipCode("1010")
            .build();
        venue = venueRepository.save(venue);

        Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
            .withName("Stage Test")
            .build();
        floorplan = floorplanRepository.save(floorplan);

        Artist artist = Artist.ArtistBuilder.anArtist()
            .withFirstName("Example Name")
            .withLastName("Example Name")
            .withArtistName("artistName")
            .build();

        artist = artistRepository.save(artist);

        Event event = Event.EventBuilder.anEvent()
            .withCategory(CONCERT)
            .withDescription("Example Description")
            .withStartDate(LocalDate.now().minusMonths(2))
            .withEndDate(LocalDate.now().plusMonths(2))
            .withName("Test event 1212121!")
            .build();

        eventRepository.save(event);

        Performance performance = Performance.PerformanceBuilder.aPerformance()
            .withStartDate(LocalDateTime.now().minusHours(2))
            .withEndDate(LocalDateTime.now().plusHours(2))
            .withEvent(event)
            .withVenue(venue)
            .withArtists(List.of(artist))
            .withSaleFigures(1L)
            .withFloorplan(floorplan)
            .withEconomicalPrice(3000L)
            .withStandardPrice(1000L)
            .withStandingPrice(100L)
            .withVipPrice(10000L)
            .build();

        performanceRepository.save(performance);


        Seat seat = seatRepository.save(Seat.SeatBuilder.aSeat()
            .withFloorplan(floorplan)
            .withSeatCategory(SeatCategory.STANDARD)
            .withRowNr(1)
            .withColNr(1)
            .build());


        Ticket ticket = ticketRepository.save(
            Ticket.TicketBuilder.aTicket()
                .withUser(user)
                .withPerformance(performance)
                .withPrice(1500L)
                .withPaymentStatus(PaymentStatus.PAYED)
                .withSeat(seat)
                .withUuid(UUID.randomUUID())
                .build()
        );

        // When
        service.addLoyaltyPointsToUsers();

        // Then
        ApplicationUser updated = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(1, updated.getLoyaltyPoints());
    }
}
