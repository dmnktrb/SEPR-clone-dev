package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Random;

@Component
@DependsOn({"performanceDataGenerator", "seatDataGenerator", "applicationUserDataGenerator"})
public class TicketDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final Random random = new Random();

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatRepository seatRepository;
    private final ApplicationUserRepository applicationUserRepository;

    public TicketDataGenerator(TicketRepository ticketRepository,
                               PerformanceRepository performanceRepository,
                               SeatRepository seatRepository,
                               ApplicationUserRepository applicationUserRepository) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.seatRepository = seatRepository;
        this.applicationUserRepository = applicationUserRepository;
    }

    @Transactional
    public void generateTickets() {
        LOGGER.info("=== Starting ticket data generation ===");

        if (ticketRepository.count() > 0) {
            LOGGER.info("Tickets already generated");
            return;
        }

        List<Performance> performances = performanceRepository.findAll();
        List<Seat> seats = seatRepository.findAll();
        List<ApplicationUser> users = applicationUserRepository.findAll();

        if (performances.isEmpty() || seats.isEmpty() || users.isEmpty()) {
            LOGGER.error("Cannot generate tickets - missing performances, seats, or users");
            return;
        }

        LOGGER.info("Generating tickets for {} performances", performances.size());

        for (Performance performance : performances) {


            List<Seat> performanceSeats = seats.stream()
                .filter(seat -> seat.getFloorplan().equals(performance.getFloorplan()))
                .toList();

            if (performanceSeats.isEmpty()) {
                LOGGER.warn("No seats found for performance {} floorplan", performance.getId());
                continue;
            }

            //Tickets for 20-50% of the seats
            int ticketsToGenerate = (int) (performanceSeats.size() * (0.2 + random.nextDouble() * 0.3));
            ticketsToGenerate = Math.min(ticketsToGenerate, performanceSeats.size());

            LOGGER.debug("Generating {} tickets for performance {}", ticketsToGenerate, performance.getId());

            for (int i = 0; i < ticketsToGenerate; i++) {
                Seat seat = performanceSeats.get(i);
                ApplicationUser user = users.get(random.nextInt(users.size()));

                Long price = switch (seat.getSeatCategory()) {
                    case VIP -> performance.getVipPrice();
                    case STANDARD -> performance.getStandardPrice();
                    case ECONOMICAL -> performance.getEconomicalPrice();
                    case STANDING -> performance.getStandingPrice();
                };

                Ticket ticket = Ticket.TicketBuilder.aTicket()
                    .withSeat(seat)
                    .withUser(user)
                    .withPerformance(performance)
                    .withPrice(price)
                    .withPaymentStatus(PaymentStatus.PAYED) // Or other statuses if needed
                    .build();

                ticketRepository.save(ticket);
            }
        }

        LOGGER.info("=== Ticket generation completed ===");
    }
}