package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketCleanupService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketCleanupServiceImpl implements TicketCleanupService {

    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;

    public TicketCleanupServiceImpl(PerformanceRepository performanceRepository, TicketRepository ticketRepository) {
        this.performanceRepository = performanceRepository;
        this.ticketRepository = ticketRepository;
    }

    @Scheduled(fixedRate = 300000) // every 5 minutes
    public void cancelReservedTicketsBeforePerformance() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime targetTime = now.plusMinutes(30);

        // Find performances starting in the next minute (tolerance window)
        List<Performance> performances = performanceRepository
            .findByStartDateBetween(targetTime.minusMinutes(1), targetTime.plusMinutes(1));

        for (Performance performance : performances) {
            List<Ticket> reservedTickets = ticketRepository.findByPerformanceIdAndPaymentStatusIn(performance.getId(), List.of(PaymentStatus.RESERVED));
            for (Ticket ticket : reservedTickets) {
                ticket.setPaymentStatus(PaymentStatus.CANCELLED);
            }
            ticketRepository.saveAll(reservedTickets);
        }
    }

}
