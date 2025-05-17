package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.List;
import java.util.Objects;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Version for optimistic locking.
     */
    @Version
    private Long version;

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
     * The ticket for this seat.
     */
    @OneToMany(mappedBy = "seat")
    private List<Ticket> tickets;

    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    private Floorplan floorplan;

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
     * Get version.
     *
     * @return version
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Set version.
     *
     * @param version version
     */
    public void setVersion(Long version) {
        this.version = version;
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
     * Getter for the ticket associated with the seat.
     *
     * @return the ticket
     */
    public List<Ticket> getTickets() {
        return tickets;
    }

    /**
     * Setter for the ticket associated with the seat.
     *
     * @param tickets the tickets to set
     */
    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    /**
     * Getter for floorplan the seat is located at.
     *
     * @return floorplan
     */
    public Floorplan getFloorplan() {
        return floorplan;
    }

    /**
     * Setter for the floorplan the seats belongs to.
     *
     * @param floorplan the seat belongs to
     */
    public void setFloorplan(Floorplan floorplan) {
        this.floorplan = floorplan;
    }

    @Override
    public String toString() {
        return "Seat{"
            + "id=" + id
            + ", seatCategory=" + seatCategory
            + ", colNr=" + colNr
            + ", rowNr=" + rowNr
            + ", floorplan=" + floorplan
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

        if (id != null && seat.id != null) {
            return Objects.equals(id, seat.id);
        }

        if (colNr != seat.colNr) {
            return false;
        }
        if (rowNr != seat.rowNr) {
            return false;
        }
        if (!Objects.equals(seatCategory, seat.seatCategory)) {
            return false;
        }
        if (!Objects.equals(floorplan, seat.floorplan)) {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        if (id != null) {
            return id.hashCode();
        }
        int result = seatCategory != null ? seatCategory.hashCode() : 0;
        result = 31 * result + colNr;
        result = 31 * result + rowNr;
        return result;
    }

    public static final class SeatBuilder {
        private Long id;
        private SeatCategory seatCategory;
        private int colNr;
        private List<Ticket> tickets;
        private int rowNr;
        private Floorplan floorplan;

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

        public SeatBuilder withTickets(List<Ticket> tickets) {
            this.tickets = tickets;
            return this;
        }

        public SeatBuilder withRowNr(int rowNr) {
            this.rowNr = rowNr;
            return this;
        }

        public SeatBuilder withFloorplan(Floorplan floorplan) {
            this.floorplan = floorplan;
            return this;
        }

        public Seat build() {
            Seat seat = new Seat();
            seat.setId(id);
            seat.setSeatCategory(seatCategory);
            seat.setColNr(colNr);
            seat.setTickets(tickets);
            seat.setRowNr(rowNr);
            seat.setFloorplan(floorplan);
            return seat;
        }
    }
}
