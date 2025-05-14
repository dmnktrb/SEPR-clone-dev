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

import java.util.Date;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The date and time of the performance.
     */
    @Column(nullable = false)
    private Date date;

    /**
     * The event that this performance is based on.
     */
    @ManyToOne(optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "event_id")
    private Event event;

    /**
     * The venue used for this performance.
     */
    @ManyToOne(optional = false, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "venue_id")
    private Venue venue;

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
    public Date getDate() {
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
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Setter for the venue of the performance.
     *
     * @param venue the new date of this performance
     */
    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    @Override
    public String toString() {
        return "Performance{"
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

        if (!date.equals(that.date)) {
            return false;
        }
        if (!event.equals(that.event)) {
            return false;
        }
        return id != null ? id.equals(that.id) : that.id == null;
    }

    @Override
    public int hashCode() {
        int result = 31;
        result = 31 * result + date.hashCode();
        result = 31 * result + event.hashCode();
        result = 31 * result + venue.hashCode();
        return result;
    }

    public static final class PerformanceBuilder {
        private Date date;
        private Event event;
        private Venue venue;

        private PerformanceBuilder() {
        }

        public static PerformanceBuilder aPerformance() {
            return new PerformanceBuilder();
        }


        public PerformanceBuilder withDate(Date date) {
            this.date = date;
            return this;
        }

        public PerformanceBuilder withEvent(Event event) {
            this.event = event;
            return this;
        }

        public PerformanceBuilder withVenue(Venue venue) {
            this.venue = venue;
            return this;
        }

        public Performance build() {
            Performance performance = new Performance();
            performance.setDate(date);
            performance.setEvent(event);
            performance.setVenue(venue);
            return performance;
        }
    }
}
