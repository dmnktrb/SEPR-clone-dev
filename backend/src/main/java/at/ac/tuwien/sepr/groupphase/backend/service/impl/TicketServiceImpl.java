package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TicketServiceImpl implements TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TicketRepository ticketRepository;
    private final TicketValidator ticketValidator;
    private final ApplicationUserRepository applicationUserRepository;
    private final PaymentCardRepository paymentCardRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatRepository seatRepository;
    private final TicketMapper ticketMapper;


    public TicketServiceImpl(TicketRepository ticketRepository,
                             TicketValidator ticketValidator,
                             ApplicationUserRepository applicationUserRepository,
                             PaymentCardRepository paymentCardRepository,
                             PerformanceRepository performanceRepository,
                             SeatRepository seatRepository,
                             TicketMapper ticketMapper) {
        this.ticketRepository = ticketRepository;
        this.ticketValidator = ticketValidator;
        this.applicationUserRepository = applicationUserRepository;
        this.paymentCardRepository = paymentCardRepository;
        this.performanceRepository = performanceRepository;
        this.seatRepository = seatRepository;
        this.ticketMapper = ticketMapper;
    }

    @Override
    public PurchaseTicketResponseDto createPaidTicket(PurchaseTicketDto purchaseTicketDto) throws ValidationException {
        LOGGER.info("Processing buying tickets...");
        ticketValidator.validateTicketPurchaseDtoForPurchase(purchaseTicketDto);
        if (purchaseTicketDto.saveCard()) {
            PaymentCardForPaymentDto cardDetails = purchaseTicketDto.paymentCardForPaymentDto();

            ApplicationUser user = applicationUserRepository.getOne(purchaseTicketDto.userId());
            if (user == null) {
                throw new UsernameNotFoundException("User not found");
            }

            PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
                .withCardNumber(cardDetails.cardNumber())
                .withCardHolderName(cardDetails.cardHolderName())
                .withCvvNumber(cardDetails.cvvNumber())
                .withExpiryDate(cardDetails.expiryDate())
                .withApplicationUser(user)
                .build();

            paymentCardRepository.save(paymentCard);
        }

        List<CreateTicketDto> ticketDtoList = purchaseTicketDto.createTicketDto();

        List<UUID> uuids = new ArrayList<>();

        ticketDtoList.forEach(ticketDto -> {
            Performance performance = performanceRepository.getOne(ticketDto.performanceId());
            Seat seat = seatRepository.findByPerformanceIdAndCoordinates(performance.getId(), ticketDto.seatRow(), ticketDto.seatColumn());
            if (seat == null) {
                throw new NotFoundException("Cannot find given seat");
            }
            ApplicationUser user = applicationUserRepository.getOne(purchaseTicketDto.userId());

            Ticket ticket = Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPerformance(performance)
                .withPrice(ticketDto.price())
                .withUser(user)
                .withSeat(seat)
                .withSeatCategory(seat.getSeatCategory())
                .build();

            ticketRepository.save(ticket);

            uuids.add(ticket.getUuid());
        });
        return ticketMapper.uuidsToPurchaseTicketResponseDto(uuids);
    }
}
