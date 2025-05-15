package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Component
@DependsOn({"performanceDataGenerator", "venueDataGenerator", "eventDataGenerator"})
public class SeatDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int SEATS_PER_ROW = 20;
    private static final int ROWS_PER_VENUE = 10;

    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;
    private final VenueRepository venueRepository;

    public SeatDataGenerator(SeatRepository seatRepository,
                             PerformanceRepository performanceRepository,
                             TicketRepository ticketRepository,
                             VenueRepository venueRepository) {
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.ticketRepository = ticketRepository;
        this.venueRepository = venueRepository;
    }

    @Transactional
    public void generateSeats() {
        if (seatRepository.count() > 0) {
            LOGGER.debug("Seats already generated");
            return;
        }

        LOGGER.debug("Generating seat entries");

        List<Venue> venues = venueRepository.findAllTestVenues();

        if (venues.isEmpty()) {
            LOGGER.error("Cannot generate seats - no venues available");
            return;
        }

        // Process venues one by one
        for (Venue venue : venues) {
            generateSeatsForVenue(venue);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void generateSeatsForVenue(Venue venue) {
        LOGGER.debug("Creating seats for venue: {}", venue.getId());

        for (int row = 1; row <= ROWS_PER_VENUE; row++) {
            for (int col = 1; col <= SEATS_PER_ROW; col++) {
                SeatCategory category = determineCategory(row);

                // Create and save each seat individually
                Seat seat = Seat.SeatBuilder.aSeat()
                    .withColNr(col)
                    .withRowNr(row)
                    .withSeatCategory(category)
                    .withVenue(venue)
                    .build();

                // Save each seat in its own transaction
                saveSeatIndividually(seat);
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSeatIndividually(Seat seat) {
        seatRepository.save(seat);
        seatRepository.flush();
    }

    private SeatCategory determineCategory(int row) {
        if (row <= 2) {
            return SeatCategory.VIP;
        }

        if (row <= 4) {
            return SeatCategory.STANDARD;
        }

        if (row <= 6) {
            return SeatCategory.ECONOMICAL;
        }

        return SeatCategory.STANDING;
    }
}