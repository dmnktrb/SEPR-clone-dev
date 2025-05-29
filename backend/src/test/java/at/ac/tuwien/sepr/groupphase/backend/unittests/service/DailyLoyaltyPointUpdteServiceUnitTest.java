package at.ac.tuwien.sepr.groupphase.backend.unittests.service;


import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DailyLoyaltyPointUpdateServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Rollback(true)
@Transactional
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test")
public class DailyLoyaltyPointUpdteServiceUnitTest {
    @Mock
    private ApplicationUserRepository userRepository;

    @Mock
    private PerformanceRepository performanceRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private DailyLoyaltyPointUpdateServiceImpl service;

    @Test
    void addLoyaltyPointsToUsers_shouldAddCorrectPointsAndSaveUsers() {

        LocalDateTime now = LocalDateTime.now();
        Performance performance = new Performance();
        performance.setId(1L);
        performance.setStartDate(now.minusHours(5)); // inside the 24h window

        List<Performance> performances = List.of(performance);
        when(performanceRepository.findByStartDateBetween(any(), any())).thenReturn(performances);

        ApplicationUser user = new ApplicationUser();
        user.setId(42L);
        user.setLoyaltyPoints(5);

        Ticket ticket = new Ticket();
        ticket.setId(100L);
        ticket.setPrice(2000L); // €20.00 → 2 points
        ticket.setUser(user);

        List<Ticket> tickets = List.of(ticket);
        when(ticketRepository.findByPerformanceIdAndPaymentStatusAndUserNotNull(eq(1L), eq(PaymentStatus.PAYED)))
            .thenReturn(tickets);

        service.addLoyaltyPointsToUsers();

        assertEquals(7, user.getLoyaltyPoints()); // 5 + 2

        verify(userRepository).saveAll(argThat(users -> {
            ApplicationUser updated = users.iterator().next();
            return updated.getId() == 42L && updated.getLoyaltyPoints() == 7;
        }));
    }
}
