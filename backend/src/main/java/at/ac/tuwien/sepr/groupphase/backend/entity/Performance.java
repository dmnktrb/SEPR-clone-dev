package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a performance of an event.
 */
@Entity
@Table(name = "performance")
public class Performance {

    /**
     * A unique ID to identify a specific performance.
     */
    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    /**
     * The date and time of the performance.
     */
    @Column(nullable = false)
    private LocalDateTime date;

    /**
     * The event that this performance is based on.
     */
    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "event_id")
    private Event event;

    /**
     * The venue used for this performance.
     */
    @ManyToOne(optional = false, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "floorplan_id")
    private Venue venue;

    /**
     * Seats of the performance.
     */
    @OneToMany(mappedBy = "performance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats = new ArrayList<>();

    /**
     * Getter for the ID of the performance.
     *
     * @return the ID of this performance
     */
    public Long getId() {
        return id;
    }

    /**
     * Getter for the date of the performance.
     *
     * @return the date of this performance
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Getter for the event of the performance.
     *
     * @return the event of this performance
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Getter for the venue of the performance.
     *
     * @return the venue of this performance
     */
    public Venue getVenue() {
        return venue;
    }

    /**
     * Get seats of the performance.
     *
     * @return seats of the performance
     */
    public List<Seat> getSeats() {
        return seats;
    }

    /**
     * Set seats of the performance.
     *
     * @param seats seats to be set
     */
    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    /**
     * Setter for the ID of the performance.
     *
     * @param id the new id of this performance
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Setter for the event of the performance.
     *
     * @param event the new event of this performance
     */
    public void setEvent(Event event) {
        this.event = event;
    }

    /**
     * Setter for the date of the performance.
     *
     * @param date the new date of this performance
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /**
     * Setter for the venue of the performance.
     *
     * @param venue the new date of this performance
     */
    public void setFloorplan(Venue venue) {
        this.venue = venue;
    }

    @Override
    public String toString() {
        return "Performance{"
            + "id=" + id
            + ", date=" + date
            + ", event=" + (event != null ? event.getId() : null)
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

        Performance that = (Performance) o;

        if (!id.equals(that.id)) {
            return false;
        }
        if (!date.equals(that.date)) {
            return false;
        }
        if (!event.equals(that.event)) {
            return false;
        }
        return venue.equals(that.venue);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + date.hashCode();
        result = 31 * result + event.hashCode();
        result = 31 * result + venue.hashCode();
        return result;
    }

    public static final class PerformanceBuilder {
        private Long id;
        private LocalDateTime date;
        private Event event;
        private Venue venue;

        private PerformanceBuilder() {
        }

        public static PerformanceBuilder aPerformance() {
            return new PerformanceBuilder();
        }

        public PerformanceBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public PerformanceBuilder withDate(LocalDateTime date) {
            this.date = date;
            return this;
        }

        public PerformanceBuilder withEvent(Event event) {
            this.event = event;
            return this;
        }

        public PerformanceBuilder withFloorplan(Venue venue) {
            this.venue = venue;
            return this;
        }

        public Performance build() {
            Performance performance = new Performance();
            performance.setId(id);
            performance.setDate(date);
            performance.setEvent(event);
            performance.setFloorplan(venue);
            return performance;
        }
    }
}
