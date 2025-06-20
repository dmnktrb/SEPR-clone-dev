package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReserveTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.entity.QrCodeLink;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;

import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.QrCodeRepository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.SeatMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;

import at.ac.tuwien.sepr.groupphase.backend.service.EmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderEnddate;
import at.ac.tuwien.sepr.groupphase.backend.service.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.TicketValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.lang.invoke.MethodHandles;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Objects;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.UUID.fromString;

/**
 * Implementation of {@link TicketService} that handles ticket-related business logic.
 */
@Service
public class TicketServiceImpl implements TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TicketRepository ticketRepository;
    private final TicketValidator ticketValidator;
    private final ApplicationUserRepository applicationUserRepository;
    private final PaymentCardRepository paymentCardRepository;
    private final PerformanceRepository performanceRepository;
    private final ReceiptRepository receiptRepository;
    private final OrderService orderService;
    private final SeatRepository seatRepository;
    private final TicketMapper ticketMapper;
    private final SeatMapper seatMapper;
    private final OrderRepository orderRepository;
    private final QrCodeRepository qrCodeRepository;
    private final EmailService emailService;

    LocalDateTime nowPlus30 = LocalDateTime.now().plusMinutes(30);


    @Autowired
    public TicketServiceImpl(TicketRepository ticketRepository,
                             TicketValidator ticketValidator,
                             ApplicationUserRepository applicationUserRepository,
                             PaymentCardRepository paymentCardRepository,
                             PerformanceRepository performanceRepository,
                             SeatRepository seatRepository,
                             TicketMapper ticketMapper,
                             OrderService orderService,
                             SeatMapper seatMapper,
                             ReceiptRepository receiptRepository,
                             QrCodeRepository qrCodeRepository,
                             OrderRepository orderRepository, EmailService emailService) {
        this.ticketRepository = ticketRepository;
        this.ticketValidator = ticketValidator;
        this.applicationUserRepository = applicationUserRepository;
        this.paymentCardRepository = paymentCardRepository;
        this.performanceRepository = performanceRepository;
        this.seatRepository = seatRepository;
        this.ticketMapper = ticketMapper;
        this.seatMapper = seatMapper;
        this.orderService = orderService;
        this.receiptRepository = receiptRepository;
        this.orderRepository = orderRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public PurchaseTicketResponseDto createPaidTicket(PurchaseTicketDto purchaseTicketDto) throws ValidationException, NotFoundException, MessagingException {
        LOGGER.info("Processing buying tickets...");
        ticketValidator.validateTicketPurchaseDtoForPurchase(purchaseTicketDto);

        if (purchaseTicketDto.saveCard()) {
            PaymentCardForPaymentDto cardDetails = purchaseTicketDto.paymentCardForPaymentDto();

            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            ApplicationUser user = applicationUserRepository.findUserByEmail(email);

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

        List<CreateTicketDto> ticketDtoList = purchaseTicketDto.createTicketDtos();
        List<UUID> uuids = new ArrayList<>();

        float orderPrice = 0.0F;

        List<Ticket> ticketList = new ArrayList<>();

        for (CreateTicketDto ticketDto : ticketDtoList) {
            Optional<Performance> performanceOptional = performanceRepository.findById(ticketDto.performanceId());

            if (performanceOptional.isEmpty()) {
                throw new NotFoundException("Cannot find performance with id: " + ticketDto.performanceId());
            }
            Performance performance = performanceOptional.get();

            if (performance.getStartDate().isBefore(LocalDateTime.now().minusMinutes(30))) {
                throw new ValidationException("Validation failed", List.of("Performance already took place"));
            }

            Seat seat = seatRepository.findByPerformanceIdAndCoordinates(
                performance.getId(), ticketDto.seatRow(), ticketDto.seatColumn()
            );

            if (seat == null) {
                throw new NotFoundException("Cannot find given seat");
            }

            long price;
            switch (seat.getSeatCategory()) {
                case ECONOMICAL:
                    price = performance.getEconomicalPrice();
                    break;
                case STANDARD:
                    price = performance.getStandardPrice();
                    break;
                case VIP:
                    price = performance.getVipPrice();
                    break;
                case STANDING:
                    price = performance.getStandingPrice();
                    break;
                default:
                    throw new NotFoundException("Can't find seat category: " + seat.getSeatCategory());
            }

            orderPrice += ((float) price);

            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            ApplicationUser user = applicationUserRepository.findUserByEmail(email);

            if (user == null) {
                throw new UsernameNotFoundException("User not found");
            }

            Ticket ticket = Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.PAYED)
                .withPerformance(performance)
                .withPrice(price)
                .withUser(user)
                .withSeat(seat)
                .withSeatCategory(seat.getSeatCategory())
                .build();

            ticketList.add(ticket);
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        Order o = Order.OrderBuilder.anOrder()
            .withOrderDate(LocalDateTime.now())
            .withOrderType(OrderType.TICKET)
            .withPrice(orderPrice)
            .withUser(user)
            .withCity(purchaseTicketDto.city())
            .withCountry(purchaseTicketDto.country())
            .withFirstName(purchaseTicketDto.firstname())
            .withLastName(purchaseTicketDto.lastname())
            .withHouseNr(purchaseTicketDto.houseNr())
            .withStreet(purchaseTicketDto.street())
            .withZipCode(purchaseTicketDto.zipCode())
            .build();

        orderRepository.save(o);

        for (Ticket ticket : ticketList) {
            ticket.setOrder(o);
            ticketRepository.saveAndFlush(ticket);

            uuids.add(ticket.getUuid());
        }

        return ticketMapper.uuidsToPurchaseTicketResponseDto(uuids);
    }

    @Override
    @Transactional
    public PurchaseTicketResponseDto createReservedTicket(ReserveTicketDto reserveTicketDto) throws ValidationException, NotFoundException, MessagingException {
        ticketValidator.validateReserveTicketDtoForReservation(reserveTicketDto);

        List<CreateTicketDto> ticketDtoList = reserveTicketDto.createTicketDtos();

        List<UUID> uuids = new ArrayList<>();

        float orderPrice = 0.0F;

        List<Ticket> ticketList = new ArrayList<>();

        for (CreateTicketDto ticketDto : ticketDtoList) {
            Optional<Performance> performanceOptional = performanceRepository.findById(ticketDto.performanceId());

            Performance performance = performanceOptional.orElse(null);

            if (performance.getStartDate().isBefore(LocalDateTime.now())) {
                throw new ValidationException("Validation failed", List.of("Performance already took place"));
            }

            Seat seat = seatRepository.findByPerformanceIdAndCoordinates(
                performance.getId(), ticketDto.seatRow(), ticketDto.seatColumn()
            );

            if (seat == null) {
                throw new NotFoundException("Cannot find given seat");
            }

            long price = 0;

            switch (seat.getSeatCategory()) {
                case ECONOMICAL:
                    price = performance.getEconomicalPrice();
                    break;
                case STANDARD:
                    price = performance.getStandardPrice();
                    break;
                case VIP:
                    price = performance.getVipPrice();
                    break;
                case STANDING:
                    price = performance.getStandingPrice();
                    break;
                default:
                    throw new NotFoundException("Cant find seat category: " + seat.getSeatCategory());
            }

            String email = SecurityContextHolder.getContext().getAuthentication().getName();

            ApplicationUser user = applicationUserRepository.findUserByEmail(email);

            Ticket ticket = Ticket.TicketBuilder.aTicket()
                .withPaymentStatus(PaymentStatus.RESERVED)
                .withPerformance(performance)
                .withPrice(price)
                .withUser(user)
                .withSeat(seat)
                .withSeatCategory(seat.getSeatCategory())
                .build();

            orderPrice += ((float) price);

            ticketList.add(ticket);
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        ApplicationUser user = applicationUserRepository.findUserByEmail(email);

        Order o = Order.OrderBuilder.anOrder()
            .withOrderDate(LocalDateTime.now().minusDays(1))
            .withOrderType(OrderType.TICKET)
            .withPrice(orderPrice)
            .withUser(user)
            .withCity(user.getCity())
            .withCountry(user.getCountry())
            .withFirstName(user.getFirstName())
            .withLastName(user.getLastName())
            .withHouseNr(user.getHouseNr())
            .withStreet(user.getStreet())
            .withZipCode(user.getZipCode())
            .build();

        o = orderRepository.saveAndFlush(o);

        for (Ticket ticket : ticketList) {
            ticket.setOrder(o);
            ticketRepository.saveAndFlush(ticket);

            LOGGER.info(String.valueOf(ticketRepository.count()));


            uuids.add(ticket.getUuid());
        }

        LOGGER.info(String.valueOf(orderRepository.count()));


        this.emailService.sendReservationMailAsHtml(email, "Ticket Reservation Confirmed", user.getFirstName() + " " + user.getLastName(), ticketList);
        return ticketMapper.uuidsToPurchaseTicketResponseDto(uuids);
    }

    @Override
    public void deleteTicketsBasedOrderId(Long orderId) {
        LOGGER.info("Deleting tickets based order id {}", orderId);
        ticketRepository.changeToCancelledBasedOnOrderId(orderId);
    }

    @Override
    @Transactional
    public void removeTicketsFromOrderBasedOnIds(List<Long> ticketIds, Long orderId) throws ValidationException, MessagingException {
        LOGGER.info("Removing tickets based order id {}", orderId);
        AtomicLong changeInPrice = new AtomicLong(0);
        this.orderService.validateOrder(orderId);
        PaymentStatus paymentStatus = ticketRepository.getPaymentStatusesByOrderId(orderId).getFirst();
        ticketIds.forEach(ticketId -> {
            try {
                this.ticketValidator.validateTicketForCancellation(this.ticketRepository.getTicketById(ticketId));
            } catch (ValidationException e) {
                throw new RuntimeException(e);
            }
            this.ticketRepository.changeCancelledBasedOnOrderAndTicketId(orderId, ticketId);
            changeInPrice.addAndGet(this.ticketRepository.getTicketById(ticketId).getPrice());
        });
        System.out.println(changeInPrice);
        if (paymentStatus == PaymentStatus.RESERVED) {
            ticketIds.forEach(ticketId -> {
                Ticket ticket = ticketRepository.getTicketById(ticketId);
                ticket.setUser(null);
                ticketRepository.delete(ticket);
            });
            Order oldOder = this.orderService.getOrderById(orderId);
            oldOder.setPrice(oldOder.getPrice() - changeInPrice.get());
            this.orderService.saveOrder(oldOder);

        } else {
            LOGGER.info("Creating new Order for cancelled Tickets {}", orderId);
            Order cancelledOrder = this.orderService.createNewOrderForCancellation(orderId, changeInPrice.get(), paymentStatus);
            ticketIds.forEach(ticketId -> {
                this.ticketRepository.changeOrderIdToCancellationOrderId(cancelledOrder, ticketId);
            });
        }
        LOGGER.info("Checking if Order {} has no Tickets left", orderId);
        System.out.println(this.ticketRepository.countTicketsByOrderId(orderId));
        if (this.ticketRepository.countTicketsByOrderId(orderId) == 0 && !(PaymentStatus.PAYED.equals(paymentStatus))) {
            this.orderService.deleteOrder(orderId);
        }
    }

    @Override
    public List<TicketDto> getAllTicketsBasedOnOrderId(Long orderId) {
        List<Ticket> ticketsOfOrder = this.ticketRepository.getAllTicketsMatchingOrderId(orderId);
        return ticketsOfOrder.stream()
            .map(ticket -> new TicketDto(
                ticket.getId(),
                ticket.getSeat().getSeatCategory(),
                ticket.getSeat().getColNr(),
                ticket.getSeat().getRowNr(),
                ticket.getPrice()))
            .toList();
    }

    @Override
    @Transactional
    public PurchaseTicketResponseDto purchaseReservedTickets(Long orderId) throws ValidationException, MessagingException {
        LOGGER.info("Getting Tickets based on order id {}", orderId);
        this.ticketValidator.validateReservedTicketsForPurchase(orderId);
        List<Ticket> matchingTickets = this.ticketRepository.getAllTicketsMatchingOrderId(orderId);
        matchingTickets.forEach(ticket -> ticket.setPaymentStatus(PaymentStatus.PAYED));
        ticketRepository.saveAll(matchingTickets);
        return new PurchaseTicketResponseDto(this.ticketRepository.getUuidsByTicketId(orderId));
    }



    @Override
    public List<String> generateQrCodesForTickets(Long orderId, List<Long> ticketIds) {
        List<String> qrCodeUrls = new ArrayList<>();
        for (Long ticketId : ticketIds) {
            Ticket ticket = ticketRepository.getTicketById(ticketId);
            QrCodeLink existing = qrCodeRepository.getQrCodeLinkByTicketId(ticketId);
            if (existing == null) {
                UUID uuid = UUID.randomUUID();

                String hash = generateQrCodeHash(ticket);
                QrCodeLink newQr = QrCodeLink.QrCodeLinkBuilder.aQrCodeLink()
                    .withTicket(ticket)
                    .withUuid(uuid)
                    .withUrl(hash + "/" + uuid + "/" + ticket.getUuid())
                    .build();
                qrCodeRepository.save(newQr);
                qrCodeUrls.add(newQr.getUrl());
            } else {
                qrCodeUrls.add(existing.getUrl());
            }
        }
        return qrCodeUrls;
    }

    @Override
    public String validateTicket(String hash, String ticketUuid, String qrCodeUuid) {
        UUID qrUuid = fromString(qrCodeUuid);
        UUID ticketUuidForData = fromString(ticketUuid);
        QrCodeLink qrCode = this.qrCodeRepository.findByQrCodeUuid(qrUuid);
        Ticket ticket = this.ticketRepository.findTicketByUuid(ticketUuidForData);
        if (Objects.equals(hash, "oldTicket")) {
            return "Invalid Ticket";
        } else {
            if (ticket.getPaymentStatus() == PaymentStatus.RESERVED || ticket.getPaymentStatus() == PaymentStatus.CANCELLED) {
                return "Invalid Ticket";
            }
            if (qrCode.getUrl().split("/")[0].equals("oldTicket")) {
                return "Invalid Ticket";
            }
        }
        qrCode.setUrl("oldTicket/" + qrUuid + "/" + ticket.getUuid());
        this.qrCodeRepository.save(qrCode);
        return "Valid Ticket";
    }

    @Override
    public DetailedTicketDto getTicketByUuid(String ticketUuid) {
        UUID ticketUuidForData = fromString(ticketUuid);
        Ticket ticket = this.ticketRepository.findTicketByUuid(ticketUuidForData);
        String nameOfEvent = this.ticketRepository.findEventNameByTicketId(ticket.getId());
        return new DetailedTicketDto(
            ticket.getId(),
            ticket.getPerformance().getId(),
            ticket.getSeat().getSeatCategory(),
            ticket.getSeat().getColNr(),
            ticket.getSeat().getRowNr(),
            ticket.getPrice(),
            nameOfEvent,
            ticket.getPerformance().getStartDate());
    }

    @Override
    public Long getOrderIdByTicketId(Long ticketId) {
        LOGGER.info("Getting orderId for ticket {}", ticketId);
        Order order =  this.ticketRepository.getOrderByTicketId(ticketId);
        return order.getId();
    }

    @Override
    public void sendPurchaseEmail(Long[] tickedIds, MultipartFile[] qr) throws MessagingException {
        LOGGER.info("Sending purchase confirmation Mail for tickets {}", Arrays.toString(tickedIds));
        List<Ticket> tickets = Arrays.stream(tickedIds)
            .map(ticketRepository::getTicketById)
            .collect(Collectors.toList());
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        ApplicationUser user = applicationUserRepository.findUserByEmail(email);
        this.emailService.sendPurchaseEmailWithAttachedQrCodes(email, "Ticket Purchase Confirmed", user.getFirstName() + " " +  user.getLastName(), tickets, qr);
    }

    /**
     * Retrieves a list of tickets owned by a user filtered by event name, category, and input string.
     *
     * @param searchForEventsDto DTO containing search parameters like user email, category, and input text
     * @return a list of {@link MyTicketDto} representing the user's matching tickets
     * @throws ValidationException if the search criteria fail validation rules
     */
    public List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto) throws ValidationException {
        this.ticketValidator.validateForSearch(searchForEventsDto);

        List<Long> orderIdsOfUser = new ArrayList<>();
        List<OrderEnddate> orderEnddates = null;
        PaymentStatus status = null;
        if (!("ALL".equalsIgnoreCase(searchForEventsDto.category().trim()))) {
            status = mapStringToPaymentStatus(searchForEventsDto.category());
        }


        if ("ALL".equalsIgnoreCase(searchForEventsDto.category().trim())) {
            orderEnddates = this.ticketRepository.findOrderIdsByUserEmailAndOptionalInput(searchForEventsDto.email(), searchForEventsDto.input().trim(), nowPlus30);
        } else {
            orderEnddates = this.ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle(
                searchForEventsDto.email(), status, searchForEventsDto.input(), nowPlus30);
        }

        for (OrderEnddate orderEnddate : orderEnddates) {
            if (!orderIdsOfUser.contains(orderEnddate.getOrderId())) {
                orderIdsOfUser.add(orderEnddate.getOrderId());
            }

        }


        List<MyTicketDto> listOfMyTicketDtos = new ArrayList<>();
        if (orderIdsOfUser != null && !orderIdsOfUser.isEmpty()) {
            LOGGER.info(orderIdsOfUser.toString());
            for (Long id : orderIdsOfUser) {
                List<TicketDto> order = this.ticketRepository.findTicketDtosByOrderId(id);
                LOGGER.info(order.toString());
                if (order != null && !order.isEmpty()) {
                    LocalDateTime date = this.ticketRepository.findPerformanceDateByTicketId(order.get(0).id());
                    BigDecimal totalPrice = this.ticketRepository.findTotalPriceByOrderId(id);
                    String eventName = this.ticketRepository.findEventNameByTicketId(order.get(0).id());
                    if (searchForEventsDto.category().equals("ALL")) {
                        status = this.ticketRepository.getPaymentStatusOfTicketWithId(order.get(0).id());
                    }
                    listOfMyTicketDtos.add(new MyTicketDto(id, order, totalPrice, eventName, status, date));
                }

            }
        }

        return listOfMyTicketDtos;
    }

    /**
     * Converts a status string to its corresponding {@link PaymentStatus} enum value.
     *
     * @param statusString the status string to convert (case-insensitive)
     * @return the corresponding {@link PaymentStatus} enum value, or null if the input is null or blank
     */
    private PaymentStatus mapStringToPaymentStatus(String statusString) {
        if (statusString == null || statusString.isBlank()) {
            return null;
        }
        return PaymentStatus.valueOf(statusString.toUpperCase());
    }

    @Override
    public Stream<SeatInfoDto> getSeatingInfoForPerformance(Long performanceId) {
        return ticketRepository.findByPerformanceIdAndPaymentStatusIn(
                performanceId,
                List.of(PaymentStatus.RESERVED, PaymentStatus.PAYED))
            .stream()
            .map(seatMapper::ticketToSeatInfoDto);
    }

    private String generateQrCodeHash(Ticket ticket) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String input = ticket.getId() + "-" + ticket.getUuid() + "-" + ticket.getPerformance().getId();
            byte[] hash = digest.digest(input.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Could not generate QR code hash", e);
        }
    }



}
