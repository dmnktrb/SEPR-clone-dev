package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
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
    private static final int ROWS_PER_PERFORMANCE = 10;

    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;

    public SeatDataGenerator(SeatRepository seatRepository,
                             PerformanceRepository performanceRepository) {
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
    }

    @Transactional
    @PostConstruct
    public void generateSeats() {

        if (seatRepository.findAll().size() > 0) {
            LOGGER.debug("Seats already generated");
        } else {
            LOGGER.debug("Generating seat entries");

            List<Performance> performances = performanceRepository.findAll();

            if (performances.isEmpty()) {
                LOGGER.error("Cannot generate seats - no performances available");
                return;
            }

            int id = -1;
            for (Performance performance : performances) {
                for (int row = 1; row <= ROWS_PER_PERFORMANCE; row++) {
                    for (int col = 1; col <= SEATS_PER_ROW; col++) {
                        SeatCategory category = determineCategory(row);
                        long price = calculatePrice(category);

                        Seat seat = Seat.SeatBuilder.aSeat()
                            .withId(id--)
                            .withColNr(col)
                            .withRowNr(row)
                            .withPerformance(performance)
                            .withSeatCategory(category)
                            .withPrice(price)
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

        if (row <= 7) {
            return SeatCategory.STANDING;
        }

        if (row <= 8) {
            return SeatCategory.NOTVALID;
        }
        return SeatCategory.RESERVED;
    }

    private long calculatePrice(SeatCategory category) {
        return switch (category) {
            case VIP -> 10000L;        // 100.00 in cents
            case STANDARD -> 5000L;    // 50.00 in cents
            case ECONOMICAL -> 3000L;  // 30.00 in cents
            case STANDING -> 100L;
            case RESERVED -> 0L;       // Reserved seats are not for sale
            case NOTVALID -> 0L;      // Not valid seats
        };
    }
}