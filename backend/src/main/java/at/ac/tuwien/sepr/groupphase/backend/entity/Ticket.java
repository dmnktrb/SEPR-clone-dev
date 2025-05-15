package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Represents a ticket for a specific performance.
 */
@Entity
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The seat number for this ticket.
     */
    @ManyToOne
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;
    /**
     * The user who owns this ticket.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", nullable = false)
    private ApplicationUser user;

    /**
     * The category of the seat for this ticket.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatCategory seatCategory;

    /**
     * The performance to which this ticket belongs.
     */
    @ManyToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "performance_id", nullable = false)
    private Performance performance;

    /**
     * The price of the ticket in cents.
     */
    @Column(nullable = false)
    private Long price;

    /**
     * The current payment status of the ticket.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    /**
     * The order to which this ticket belongs.
     */
    @ManyToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "order_id")
    private Order order;



    /**
     * Returns the unique ID of this ticket.
     *
     * @return the ID of the ticket
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the seat number for which this ticket is valid.
     *
     * @return the seat
     */
    public Seat getSeat() {
        return seat;
    }

    /**
     * Returns the user who owns this ticket.
     *
     * @return the user entity
     */
    public ApplicationUser getUser() {
        return user;
    }

    /**
     * Returns the category of the seat.
     *
     * @return the seat category
     */
    public SeatCategory getSeatCategory() {
        return seatCategory;
    }

    /**
     * Returns the performance to which this ticket belongs.
     *
     * @return the performance entity
     */
    public Performance getPerformance() {
        return performance;
    }

    /**
     * Returns the price of the ticket in cents.
     *
     * @return the price in cents
     */
    public Long getPrice() {
        return price;
    }

    /**
     * Returns the current payment status of the ticket.
     *
     * @return the payment status
     */
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Returns the order associated with this ticket.
     *
     * @return the order entity
     */
    public Order getOrder() {
        return order;
    }

    /**
     * Sets the current payment status of the ticket.
     *
     * @param paymentStatus the new payment status
     */
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    /**
     * Sets the price of the ticket in cents.
     *
     * @param price the new price in cents
     */
    public void setPrice(Long price) {
        this.price = price;
    }

    /**
     * Sets the order associated with this ticket.
     *
     * @param order the order entity
     */
    public void setOrder(Order order) {
        this.order = order;
    }

    /**
     * Sets the unique ID of this ticket.
     *
     * @param id the new ID of the ticket
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Sets the seat number for which this ticket is valid.
     *
     * @param seat the new seat number
     */
    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    /**
     * Sets the user who owns this ticket.
     *
     * @param user the user entity
     */
    public void setUser(ApplicationUser user) {
        this.user = user;
    }

    /**
     * Sets the seat category of this ticket.
     *
     * @param seatCategory the new seat category
     */
    public void setSeatCategory(SeatCategory seatCategory) {
        this.seatCategory = seatCategory;
    }

    /**
     * Sets the performance to which this ticket belongs.
     *
     * @param performance the performance entity
     */
    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    @Override
    public String toString() {
        return "Ticket{"
            + "id=" + id
            + ", seat=" + seat
            + ", user=" + (user != null ? user.getId() : null)
            + ", seatCategory=" + seatCategory
            + ", performance=" + (performance != null ? performance.getId() : null)
            + ", price=" + price
            + ", paymentStatus=" + paymentStatus
            + ", order=" + (order != null ? order.getId() : null)
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Ticket ticket = (Ticket) o;

        if (seat != ticket.seat) {
            return false;
        }
        if (!id.equals(ticket.id)) {
            return false;
        }
        if (!user.equals(ticket.user)) {
            return false;
        }
        if (seatCategory != ticket.seatCategory) {
            return false;
        }
        if (!performance.equals(ticket.performance)) {
            return false;
        }
        if (!price.equals(ticket.price)) {
            return false;
        }
        if (paymentStatus != ticket.paymentStatus) {
            return false;
        }
        return order != null ? order.equals(ticket.order) : ticket.order == null;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + seat.hashCode();
        result = 31 * result + user.hashCode();
        result = 31 * result + seatCategory.hashCode();
        result = 31 * result + performance.hashCode();
        result = 31 * result + price.hashCode();
        result = 31 * result + paymentStatus.hashCode();
        result = 31 * result + (order != null ? order.hashCode() : 0);
        return result;
    }

    public static class TicketBuilder {
        private Long id;
        private Seat seat;
        private ApplicationUser user;
        private SeatCategory seatCategory;
        private Performance performance;
        private Long price;
        private PaymentStatus paymentStatus;
        private Order order;


        public static TicketBuilder aTicket() {
            return new TicketBuilder();
        }

        public TicketBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public TicketBuilder withSeat(Seat seat) {
            this.seat = seat;
            return this;
        }

        public TicketBuilder withUser(ApplicationUser user) {
            this.user = user;
            return this;
        }

        public TicketBuilder withSeatCategory(SeatCategory seatCategory) {
            this.seatCategory = seatCategory;
            return this;
        }

        public TicketBuilder withPerformance(Performance performance) {
            this.performance = performance;
            return this;
        }

        public TicketBuilder withPrice(Long price) {
            this.price = price;
            return this;
        }

        public TicketBuilder withPaymentStatus(PaymentStatus paymentStatus) {
            this.paymentStatus = paymentStatus;
            return this;
        }

        public TicketBuilder withOrder(Order order) {
            this.order = order;
            return this;
        }

        public Ticket build() {
            Ticket ticket = new Ticket();
            ticket.id = this.id;
            ticket.seat = this.seat;
            ticket.user = this.user;
            ticket.seatCategory = this.seatCategory;
            ticket.performance = this.performance;
            ticket.price = this.price;
            ticket.paymentStatus = this.paymentStatus;
            ticket.order = this.order;
            return ticket;
        }
    }

}
