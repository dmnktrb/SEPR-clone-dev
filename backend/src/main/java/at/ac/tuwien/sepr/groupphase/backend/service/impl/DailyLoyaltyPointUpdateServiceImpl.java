package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DailyLoyaltyPointUpdateService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DailyLoyaltyPointUpdateServiceImpl implements DailyLoyaltyPointUpdateService {
    private final ApplicationUserRepository userRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;

    private LocalDateTime lastRunTime;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public DailyLoyaltyPointUpdateServiceImpl(ApplicationUserRepository userRepository, PerformanceRepository performanceRepository, TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.performanceRepository = performanceRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Scheduled(cron = "0 0 20 * * ?")
    public void addLoyaltyPointsToUsers() {
        LOGGER.trace("Executing scheduled job to give loyalty points to users");
        LOGGER.info("Starting cron job, last execution time was {}", lastRunTime);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = lastRunTime != null ? lastRunTime : now.minusDays(1);
        PaymentStatus paymentStatus = PaymentStatus.PAYED;

        List<Performance> performances = performanceRepository.findByStartDateBetween(startTime, now);


        for (Performance performance : performances) {
            Map<Long, ApplicationUser> updatedUsers = new HashMap<>();
            List<Ticket> tickets = ticketRepository.findByPerformanceIdAndPaymentStatusAndUserNotNull(performance.getId(), paymentStatus);
            for (Ticket ticket : tickets) {
                ApplicationUser user = ticket.getUser();
                long userId = user.getId();

                ApplicationUser existing = updatedUsers.getOrDefault(userId, user);

                // Divide through 10 because 10 Euros are worth 1 point, and divide through 100 because
                // price is in cents
                existing.setLoyaltyPoints(existing.getLoyaltyPoints() + (int) (ticket.getPrice() / 10 / 100));
                updatedUsers.put(userId, existing);
            }
            userRepository.saveAll(updatedUsers.values());
            updatedUsers.values().forEach(user -> LOGGER.info("Updated user: {}", user));
        }
        lastRunTime = now;
    }

    @Override
    public LocalDateTime getLastRunTime() {
        return this.lastRunTime;
    }
}
