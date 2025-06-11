package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketCleanupService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketCleanupServiceImpl implements TicketCleanupService {

    private final TicketRepository ticketRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public TicketCleanupServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Scheduled(fixedRate = 300000) // every 3 minutes
    @Transactional
    @Override
    public void cancelReservedTicketsBeforePerformance() {
        LOGGER.trace("Run Scheduled job to cleanup reserved tickets");
        LOGGER.info("Run Scheduled job to cleanup reserved tickets");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.plusMinutes(30).minusMinutes(2); // 28-32 min window
        LocalDateTime windowEnd = now.plusMinutes(30).plusMinutes(2);

        int updatedCount = ticketRepository.bulkUpdateStatusForPerformancesBetween(
            windowStart,
            windowEnd,
            PaymentStatus.CANCELLED,
            List.of(PaymentStatus.RESERVED)
        );

        if (updatedCount > 0) {
            LOGGER.info("Bulk updated {} reserved tickets to CANCELLED", updatedCount);
        }
    }
}
