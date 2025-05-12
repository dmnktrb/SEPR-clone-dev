package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Represents a seat in the system.
 */
@Entity
@Table(name = "seat")
public class Seat {

    /**
     * A unique ID to identify the seat.
     */
    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;


    @Column(nullable = false)
    private SeatCategory seatCategory;

    /**
     * The seat number.
     */
    @Column(nullable = false)
    private int colNr;


    /**
     * Row number of the seat.
     */
    @Column(nullable = false)
    private int rowNr;


    /**
     * Performance the seat belongs to.
     */
    @ManyToOne
    @JoinColumn(name = "performance_id", nullable = false)
    private Performance performance;

    /**
     * The price of the seat in cents.
     */
    @Column(nullable = false)
    private Long price; // in cent

    /**
     * The order to which this seat belongs.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id")
    private Order order;

    /**
     * The user who has purchased this seat.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private ApplicationUser user;

    /**
     * The receipt associated with this seat.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "receipt_id")
    private Receipt receipt;

    /**
     * The ticket for this seat.
     */
    @OneToOne(mappedBy = "seat", cascade = CascadeType.ALL)
    private Ticket ticket;

    /**
     * Default constructor.
     */
    public Seat() {}

    /**
     * Getter for the category of the seat.
     *
     * @return the category of the seat
     */
    public SeatCategory getSeatCategory() {
        return seatCategory;
    }

    /**
     * Setter for the category of the seat.
     *
     * @param category the category to set
     */
    public void setSeatCategory(SeatCategory category) {
        this.seatCategory = category;
    }

    /**
     * Get performance the seat belongs to.
     *
     * @return performance the seat belongs to
     */
    public Performance getPerformance() {
        return performance;
    }

    /**
     * Set performance the seat belongs to.
     *
     * @param performance performance the seat belongs to, to be set
     */
    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    /**
     * Getter for the seat number.
     *
     * @return the seat number
     */
    public int getColNr() {
        return colNr;
    }

    /**
     * Setter for the seat number.
     *
     * @param colNr the seat number to set
     */
    public void setColNr(int colNr) {
        this.colNr = colNr;
    }

    /**
     * Get id.
     *
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * Set id.
     *
     * @param id id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get seat number of seat.
     *
     * @return seat
     */
    public int getRowNr() {
        return rowNr;
    }

    /**
     * Set row number of seat.
     *
     * @param rowNr row number of the seat
     */
    public void setRowNr(int rowNr) {
        this.rowNr = rowNr;
    }

    /**
     * Getter for the price of the seat.
     *
     * @return the price in cents
     */
    public long getPrice() {
        return price;
    }

    /**
     * Setter for the price of the seat.
     *
     * @param price the price to set (in cents)
     */
    public void setPrice(long price) {
        this.price = price;
    }

    /**
     * Getter for the order associated with the seat.
     *
     * @return the order
     */
    public Order getOrder() {
        return order;
    }

    /**
     * Setter for the order associated with the seat.
     *
     * @param order the order to set
     */
    public void setOrder(Order order) {
        this.order = order;
    }

    /**
     * Getter for the user who purchased the seat.
     *
     * @return the user
     */
    public ApplicationUser getUser() {
        return user;
    }

    /**
     * Setter for the user who purchased the seat.
     *
     * @param user the user to set
     */
    public void setUser(ApplicationUser user) {
        this.user = user;
    }

    /**
     * Getter for the receipt associated with the seat.
     *
     * @return the receipt
     */
    public Receipt getReceipt() {
        return receipt;
    }

    /**
     * Setter for the receipt associated with the seat.
     *
     * @param receipt the receipt to set
     */
    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

    /**
     * Getter for the ticket associated with the seat.
     *
     * @return the ticket
     */
    public Ticket getTicket() {
        return ticket;
    }

    /**
     * Setter for the ticket associated with the seat.
     *
     * @param ticket the ticket to set
     */
    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    @Override
    public String toString() {
        return "Seat{"
            + "seatCategory=" + (seatCategory != null)
            + ", colNr=" + colNr
            + ", price=" + price
            + ", order=" + (order != null ? order.getId() : null)
            + ", user=" + (user != null ? user.getId() : null)
            + ", receipt=" + (receipt != null ? receipt.getId() : null)
            + ", ticket=" + (ticket != null ? ticket.getId() : null)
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

        Seat seat = (Seat) o;

        if (colNr != seat.colNr) {
            return false;
        }
        if (price != seat.price) {
            return false;
        }
        if (!seatCategory.equals(seat.seatCategory)) {
            return false;
        }
        if (!order.equals(seat.order)) {
            return false;
        }
        if (!user.equals(seat.user)) {
            return false;
        }
        if (!receipt.equals(seat.receipt)) {
            return false;
        }
        return ticket != null ? ticket.equals(seat.ticket) : seat.ticket == null;
    }

    @Override
    public int hashCode() {
        int result = seatCategory.hashCode();
        result = 31 * result + colNr;
        result = 31 * result + (int) (price ^ (price >>> 32));
        result = 31 * result + order.hashCode();
        result = 31 * result + user.hashCode();
        result = 31 * result + receipt.hashCode();
        result = 31 * result + (ticket != null ? ticket.hashCode() : 0);
        return result;
    }

    public static final class SeatBuilder {
        private long id;
        private SeatCategory seatCategory;
        private int colNr;
        private long price;
        private Order order;
        private ApplicationUser user;
        private Receipt receipt;
        private Ticket ticket;
        private Performance performance;
        private int rowNr;

        private SeatBuilder() {}

        public static SeatBuilder aSeat() {
            return new SeatBuilder();
        }

        public SeatBuilder withId(long id) {
            this.id = id;
            return this;
        }

        public SeatBuilder withSeatCategory(SeatCategory seatCategory) {
            this.seatCategory = seatCategory;
            return this;
        }

        public SeatBuilder withColNr(int colNr) {
            this.colNr = colNr;
            return this;
        }

        public SeatBuilder withPrice(long price) {
            this.price = price;
            return this;
        }

        public SeatBuilder withOrder(Order order) {
            this.order = order;
            return this;
        }

        public SeatBuilder withUser(ApplicationUser user) {
            this.user = user;
            return this;
        }

        public SeatBuilder withReceipt(Receipt receipt) {
            this.receipt = receipt;
            return this;
        }

        public SeatBuilder withTicket(Ticket ticket) {
            this.ticket = ticket;
            return this;
        }

        public SeatBuilder withRowNr(int rowNr) {
            this.rowNr = rowNr;
            return this;
        }

        public SeatBuilder withPerformance(Performance performance) {
            this.performance = performance;
            return this;
        }



        public Seat build() {
            Seat seat = new Seat();
            seat.setId(id);
            seat.setSeatCategory(seatCategory);
            seat.setColNr(colNr);
            seat.setPrice(price);
            seat.setOrder(order);
            seat.setUser(user);
            seat.setReceipt(receipt);
            seat.setTicket(ticket);
            seat.setPerformance(performance);
            seat.setRowNr(rowNr);
            return seat;
        }
    }
}
