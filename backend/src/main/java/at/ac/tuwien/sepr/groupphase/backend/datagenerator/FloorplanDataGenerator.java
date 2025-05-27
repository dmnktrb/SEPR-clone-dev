package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@DependsOn({"performanceDataGenerator", "venueDataGenerator", "eventDataGenerator"})
public class FloorplanDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> stageNames = List.of(
        "Stadthalle A",
        "Stadthalle B",
        "Festhalle 1",
        "Festhalle 2",
        "Konzerthaus West",
        "Konzerthaus Ost",
        "Bühne Nord",
        "Bühne Süd",
        "Arena Mitte",
        "Kulturpalast"
    );
    private static final int AMOUNT_OF_FLOORPLANS = stageNames.size();

    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;
    private final VenueRepository venueRepository;
    private final FloorplanRepository floorplanRepository;

    public FloorplanDataGenerator(SeatRepository seatRepository,
                             PerformanceRepository performanceRepository,
                             TicketRepository ticketRepository,
                             VenueRepository venueRepository,
                             FloorplanRepository floorplanRepository) {
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.ticketRepository = ticketRepository;
        this.venueRepository = venueRepository;
        this.floorplanRepository = floorplanRepository;
    }

    @Transactional
    public void generateFloorpans() {
        if (floorplanRepository.count() > 0) {
            LOGGER.debug("Floorplans already generated");
            return;
        }
        LOGGER.debug("Generating floorplan entries");

        for (int i = 0; i < AMOUNT_OF_FLOORPLANS; i++) {
            Floorplan floorplan = Floorplan.FloorplanBuilder.aFloorplan()
                .withName(stageNames.get(i))
                .build();

            floorplanRepository.save(floorplan);
        }
        floorplanRepository.flush(); // so changes are taken over imediately in the persistent data store
    }

    @Transactional
    public void generateFloorplanWithSeats() {
        generateFloorpans();

        if (seatRepository.count() > 0) {
            LOGGER.debug("Seats already generated");
            return;
        }

        LOGGER.debug("Generating seat entries");

        List<Floorplan> floorplans = floorplanRepository.findAll();

        if (floorplans.isEmpty()) {
            LOGGER.error("Cannot generate seats - no floorplan entity available");
            return;
        }

        for (Floorplan floorplan : floorplans) {
            generateSeatsForFloorplan(floorplan);
        }
        seatRepository.flush();
    }

    private void generateSeatsForFloorplan(Floorplan floorplan) {
        LOGGER.debug("Creating seats for floorplan: {}", floorplan.getId());
        List<Seat> seatsToSave = new ArrayList<>();

        Random random = new Random();
        int max = 15;
        int min = 8;
        int numRows = random.nextInt((max - min) + 1) + min;
        int numCols = random.nextInt((max - min) + 1) + min;

        for (int row = 1; row <= numRows; row++) {
            for (int col = 1; col <= numCols; col++) {
                SeatCategory category = determineCategory(row);

                Seat seat = Seat.SeatBuilder.aSeat()
                    .withColNr(col)
                    .withRowNr(row)
                    .withSeatCategory(category)
                    .withFloorplan(floorplan)
                    .build();

                seatsToSave.add(seat);
            }
        }
        seatRepository.saveAll(seatsToSave);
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

        if (row <= 8) {
            return SeatCategory.STANDING;
        }

        return SeatCategory.STANDING;
    }
}