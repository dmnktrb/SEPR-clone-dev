package at.ac.tuwien.sepr.groupphase.backend.datagenerator;


import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;


@Component
public class TicketDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final Random random = new Random();
    private static final int MAX_TICKETS_PER_USER = 10;
    private static final int MAX_TICKETS_PER_ORDER = 2;

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;
    private final SeatRepository seatRepository;
    private final ApplicationUserRepository applicationUserRepository;
    private final OrderRepository orderRepository;

    public TicketDataGenerator(TicketRepository ticketRepository,
                               PerformanceRepository performanceRepository,
                               SeatRepository seatRepository,
                               ApplicationUserRepository applicationUserRepository,
                               OrderRepository orderRepository) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
        this.seatRepository = seatRepository;
        this.applicationUserRepository = applicationUserRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public void generateTickets() {
        LOGGER.info("=== Starting combined ticket and order generation ===");

        if (ticketRepository.count() > 0) {
            LOGGER.info("Tickets already generated");
            return;
        }

        List<Performance> performances = performanceRepository.findAll();
        List<Seat> seats = seatRepository.findAll();
        List<ApplicationUser> users = applicationUserRepository.findAll();

        if (performances.isEmpty() || seats.isEmpty() || users.size() < 2) {
            LOGGER.error("Cannot generate tickets - missing performances, seats, or users");
            return;
        }

        ApplicationUser user1 = users.get(0);
        ApplicationUser user2 = users.get(1);

        // Track current order and tickets for each user
        Map<ApplicationUser, Order> currentOrders = new HashMap<>();
        Map<ApplicationUser, List<Ticket>> currentOrderTickets = new HashMap<>();
        currentOrders.put(user1, null);
        currentOrders.put(user2, null);
        currentOrderTickets.put(user1, new ArrayList<>());
        currentOrderTickets.put(user2, new ArrayList<>());

        LOGGER.info("Generating tickets for {} performances", performances.size());
        int user1Tickets = 0;
        int user2Tickets = 0;

        List<Performance> performanceList = performances.stream()
            .toList();

        // Randmize perforamnces so user doesnt have the tickets of the same perofrmance until his count is full
        List<Performance> shuffledPerformances = new ArrayList<>(performanceList);
        Collections.shuffle(shuffledPerformances, random);

        // Generate 20-50% tickets for every performance
        for (Performance performance : shuffledPerformances) {
            List<Seat> performanceSeats = seats.stream()
                .filter(seat -> seat.getFloorplan().equals(performance.getFloorplan()))
                .toList();

            if (performanceSeats.isEmpty()) {
                LOGGER.warn("No seats found for performance {} floorplan", performance.getId());
                continue;
            }

            // Randmize seats and determine how many tickets should be generated for this performance
            List<Seat> shuffledSeats = new ArrayList<>(performanceSeats);
            Collections.shuffle(shuffledSeats, random);
            int ticketsToGenerate = (int) (shuffledSeats.size() * (0.2 + random.nextDouble() * 0.3));
            ticketsToGenerate = Math.min(ticketsToGenerate, shuffledSeats.size());

            LOGGER.debug("Generating {} tickets for performance {}", ticketsToGenerate, performance.getId());

            // For amount of tickets to be geenated, check if user already has enough tickets, if so create userless tickets
            for (int i = 0; i < ticketsToGenerate; i++) {
                Seat seat = shuffledSeats.get(i);

                // Assign user if we haven't reached the limit
                ApplicationUser user = null;
                if (user1Tickets < MAX_TICKETS_PER_USER) {
                    user = user1;
                    user1Tickets++;
                } else if (user2Tickets < MAX_TICKETS_PER_USER) {
                    user = user2;
                    user2Tickets++;
                }

                // If users already have enough tickets, generate some without user
                if (user == null) {
                    // Create ticket without user or order
                    createTicket(null, null, seat, performance);
                    continue; // since orders of not logged in users donthave to be saved, skip that
                }

                // Get current order of user
                Order currentOrder = currentOrders.get(user);
                List<Ticket> orderTickets = currentOrderTickets.get(user);

                // If no current order or current order is full, create a new one
                if (currentOrder == null || orderTickets.size() >= MAX_TICKETS_PER_ORDER) {
                    // If order is full then calculate hte price and save it
                    if (currentOrder != null) {
                        // Finalize the current order
                        float totalPrice = orderTickets.stream()
                            .map(t -> (float) t.getPrice())
                            .reduce(0f, Float::sum);

                        currentOrder.setPrice(totalPrice);
                        orderRepository.save(currentOrder);
                    }

                    // Create new order, save it in the db (to be updated) and add it as current order for that user
                    // Needed so tickets can be associated to it in the meantime
                    currentOrder = Order.OrderBuilder.anOrder()
                        .withUser(user)
                        .withPrice(0f) // Will be updated when order is finalized
                        .withOrderType(OrderType.TICKET)
                        .withOrderDate(LocalDateTime.now().minusDays(random.nextInt(30)))
                        .withFirstName(user.getFirstName())
                        .withLastName(user.getLastName())
                        .withCity(user.getCity())
                        .withStreet(user.getStreet())
                        .withHouseNr(user.getHouseNr())
                        .withZipCode(user.getZipCode())
                        .withCountry(user.getCountry())
                        .build();

                    currentOrder = orderRepository.save(currentOrder);
                    currentOrders.put(user, currentOrder);
                    orderTickets = new ArrayList<>();
                    currentOrderTickets.put(user, orderTickets);
                }

                // Create ticket and add to current order
                Ticket ticket = createTicket(user, currentOrder, seat, performance);
                orderTickets.add(ticket);
            }
        }

        // Finish off any remaining orders in the end
        for (ApplicationUser user : Arrays.asList(user1, user2)) {
            Order currentOrder = currentOrders.get(user);
            if (currentOrder != null) {
                List<Ticket> orderTickets = currentOrderTickets.get(user);
                float totalPrice = orderTickets.stream()
                    .map(t -> (float) t.getPrice() / 100)
                    .reduce(0f, Float::sum);

                currentOrder.setPrice(totalPrice);
                orderRepository.save(currentOrder);
            }
        }

        LOGGER.info("Assigned {} tickets to user 1 and {} tickets to user 2", user1Tickets, user2Tickets);
        LOGGER.info("=== Combined ticket and order generation completed ===");
    }

    private Ticket createTicket(ApplicationUser user, Order order, Seat seat, Performance performance) {
        Long price = switch (seat.getSeatCategory()) {
            case VIP -> performance.getVipPrice();
            case STANDARD -> performance.getStandardPrice();
            case ECONOMICAL -> performance.getEconomicalPrice();
            case STANDING -> performance.getStandingPrice();
        };

        Ticket ticket = Ticket.TicketBuilder.aTicket()
            .withSeat(seat)
            .withUser(user)
            .withOrder(order)
            .withPerformance(performance)
            .withPrice(price)
            .withPaymentStatus(PaymentStatus.PAYED)
            .build();

        return ticketRepository.save(ticket);
    }
}