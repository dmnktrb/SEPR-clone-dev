package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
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
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Component
public class SeatDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int SEATS_PER_ROW = 20;
    private static final int ROWS_PER_VENUE = 10;

    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;
    private final VenueRepository venueRepository;

    @Autowired
    public SeatDataGenerator(SeatRepository seatRepository,
                             PerformanceRepository performanceRepository,
                             TicketRepository ticketRepository,
                             VenueRepository venueRepository) {
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.ticketRepository = ticketRepository;
        this.venueRepository = venueRepository;
    }

    @PostConstruct
    public void generateSeats() {

        if (seatRepository.findAll().size() > 0) {
            LOGGER.debug("Seats already generated");
        } else {
            LOGGER.debug("Generating seat entries");

            List<Performance> performances = performanceRepository.findAllTestPerformances();
            List<Ticket> tickets = ticketRepository.findAllTestTickets();
            List<Venue> venues = venueRepository.findAllTestVenues();
            performances = performances.stream().limit(10).toList(); // Limit to 10 because 10 test entries
            tickets = tickets.stream().limit(10).toList(); // Limit to 10 because 10 test entries
            venues = venues.stream().limit(10).toList(); // Limit to 10 because 10 test entries

            if (performances.isEmpty()) {
                LOGGER.error("Cannot generate seats - no performances available");
                return;
            }

            int id = -1;
            for (Venue venue : venues) {
                for (int row = 1; row <= ROWS_PER_VENUE; row++) {
                    for (int col = 1; col <= SEATS_PER_ROW; col++) {
                        SeatCategory category = determineCategory(row);

                        Seat seat = Seat.SeatBuilder.aSeat()
                            //.withId(id--)
                            .withColNr(col)
                            .withRowNr(row)
                            .withSeatCategory(category)
                            .withVenue(venue)
                            .build();

                        LOGGER.debug("Saving seat {}", seat);
                        seatRepository.save(seat);
                    }
                }
            }
        }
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