package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Represents a seat row in a venue.
 */
@Entity
@Table(name = "seat_row")
public class SeatRow {

    /**
     * A unique ID to identify the seat row.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The row number of the seat row.
     */
    @Column(nullable = false)
    private int rowNr;

    /**
     * The venue to which this seat row belongs.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    /**
     * The default constructor for a seat row.
     */
    public SeatRow() {}

    /**
     * Getter for the ID of the seat row.
     *
     * @return the ID of this seat row
     */
    public Long getId() {
        return id;
    }

    /**
     * Setter for the ID of the seat row.
     *
     * @param id the new id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Getter for the row number of the seat row.
     *
     * @return the row number of the seat row
     */
    public int getRowNr() {
        return rowNr;
    }

    /**
     * Setter for the row number of the seat row.
     *
     * @param rowNr the new row number
     */
    public void setRowNr(int rowNr) {
        this.rowNr = rowNr;
    }

    /**
     * Getter for the venue to which this seat row belongs.
     *
     * @return the venue of this seat row
     */
    public Venue getVenue() {
        return venue;
    }

    /**
     * Setter for the venue of the seat row.
     *
     * @param venue the new venue
     */
    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    @Override
    public String toString() {
        return "SeatRow{"
            + "id=" + id
            + ", rowNr=" + rowNr
            + ", venue=" + (venue != null ? venue.getId() : null)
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

        SeatRow seatRow = (SeatRow) o;

        if (rowNr != seatRow.rowNr) {
            return false;
        }
        if (!id.equals(seatRow.id)) {
            return false;
        }
        return venue != null ? venue.equals(seatRow.venue) : seatRow.venue == null;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + rowNr;
        result = 31 * result + (venue != null ? venue.hashCode() : 0);
        return result;
    }

    public static final class SeatRowBuilder {
        private Long id;
        private int rowNr;
        private Venue venue;

        private SeatRowBuilder() {}

        public static SeatRowBuilder aSeatRow() {
            return new SeatRowBuilder();
        }

        public SeatRowBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public SeatRowBuilder withRowNr(int rowNr) {
            this.rowNr = rowNr;
            return this;
        }

        public SeatRowBuilder withVenue(Venue venue) {
            this.venue = venue;
            return this;
        }

        public SeatRow build() {
            SeatRow seatRow = new SeatRow();
            seatRow.setId(id);
            seatRow.setRowNr(rowNr);
            seatRow.setVenue(venue);
            return seatRow;
        }
    }
}
