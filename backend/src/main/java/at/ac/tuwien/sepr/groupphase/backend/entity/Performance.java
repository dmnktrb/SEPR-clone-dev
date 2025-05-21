package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The date and time of the performance.
     */
    @Column(nullable = false)
    private LocalDateTime startDate;

    /**
     * The date and time  when the performance end.
     */
    @Column(nullable = false)
    private LocalDateTime endDate;

    /**
     * The amount of tickets that were sold of this performance.
     */
    @Column(nullable = true)
    private Long saleFigures;


    /**
     * The event that this performance is based on.
     */
    @ManyToOne(optional = false, cascade = CascadeType.MERGE)
    @JoinColumn(name = "event_id")
    private Event event;

    /**
     * The venue used for this performance.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;


    @ManyToOne(optional = false)
    @JoinColumn(name = "floorplan_id", nullable = false)
    private Floorplan floorplan;


    /**
     * Price for the economical category.
     */
    @Column(nullable = false)
    private Long economicalPrice;

    /**
     * Price for the standing category.
     */
    @Column(nullable = false)
    private Long standardPrice;

    /**
     * Price for the vip category.
     */
    @Column(nullable = false)
    private Long vipPrice;

    /**
     * Price for the standing category.
     */
    @Column(nullable = false)
    private Long standingPrice;

    @Column
    private Long duration;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "artist_performance",
        joinColumns = @JoinColumn(name = "performance_id"),
        inverseJoinColumns = @JoinColumn(name = "artist_id")
    )
    private List<Artist> artists;


    /**
     * Getter for the ID of the performance.
     *
     * @return the ID of this performance
     */
    public Long getId() {
        return id;
    }


    /**
     * Getter for the event of the performance.
     *
     * @return the event of this performance
     */
    public Event getEvent() {
        return event;
    }

    public Long getSaleFigures() {
        return this.saleFigures;
    }

    public void setSaleFigures(Long saleFigures) {
        this.saleFigures = saleFigures;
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
    public void setId(Long id) {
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
     * Setter for the start date of the performance.
     *
     * @param startDate the new start date of this performance
     */
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    /**
     * Setter for the end date of the performance.
     *
     * @param endDate the end start date of this performance
     */
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    /**
     * Setter for the venue of the performance.
     *
     * @param venue the new date of this performance
     */
    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    /**
     * Getter for economical price.
     *
     * @return economical price
     */
    public Long getEconomicalPrice() {
        return economicalPrice;
    }

    /**
     * Setter for economical price.
     *
     * @param economicalPrice economical price
     */
    public void setEconomicalPrice(Long economicalPrice) {
        this.economicalPrice = economicalPrice;
    }

    /**
     * Getter for standard price.
     *
     * @returns standard price
     */
    public Long getStandardPrice() {
        return standardPrice;
    }

    /**
     * Setter for stnadard price.
     *
     * @param standardPrice standard price
     */
    public void setStandardPrice(Long standardPrice) {
        this.standardPrice = standardPrice;
    }

    /**
     * Getter for vip price.
     *
     * @return vip price
     */
    public Long getVipPrice() {
        return vipPrice;
    }

    /**
     * Setter for vip price.
     *
     * @param vipPrice vip price
     */
    public void setVipPrice(Long vipPrice) {
        this.vipPrice = vipPrice;
    }

    /**
     * Sets the artists of this performance.
     *
     * @param artists the list of artist to be set
     */
    public void setArtists(List<Artist> artists) {
        this.artists = artists;
    }

    /**
     * gets the artists that perform at this event.
     *
     * @return a list of artists that perform at this event
     */
    public List<Artist> getArtists() {
        return artists;
    }

    /**
     * Getter for standing price.
     *
     * @return standing price
     */
    public Long getStandingPrice() {
        return standingPrice;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    /**
     * Setter for standing price.
     *
     * @param standingPrice standing price
     */
    public void setStandingPrice(Long standingPrice) {
        this.standingPrice = standingPrice;
    }

    public void setDuration(long minutes) {
        this.duration = minutes;
    }

    public Long getDuration() {
        return duration;
    }

    public Floorplan getFloorplan() {
        return this.floorplan;
    }

    public void setFloorplan(Floorplan floorplan) {
        this.floorplan = floorplan;
    }

    @Override
    public String toString() {
        return "Performance{"
            + "id=" + id
            + ", startDate=" + startDate
            + ", endDate=" + endDate
            + ", event=" + (event != null ? event.getId() : null)
            + ", venue=" + (venue != null ? venue.getId() : null)
            + ", saleFigures=" + saleFigures
            + ", economicalPrice=" + economicalPrice
            + ", standardPrice=" + standardPrice
            + ", vipPrice=" + vipPrice
            + ", standingPrice=" + standingPrice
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
        if (!startDate.equals(that.startDate)) {
            return false;
        }

        if (!endDate.equals(that.endDate)) {
            return false;
        }
        if (!event.equals(that.event)) {
            return false;
        }
        if (!venue.equals(that.venue)) {
            return false;
        }
        if (!economicalPrice.equals(that.economicalPrice)) {
            return false;
        }
        if (!standardPrice.equals(that.standardPrice)) {
            return false;
        }
        if (!vipPrice.equals(that.vipPrice)) {
            return false;
        }

        if (!saleFigures.equals(that.saleFigures)) {
            return false;
        }
        if (!duration.equals(that.duration)) {
            return false;
        }
        if (!artists.equals(that.artists)) {
            return false;
        }
        return standingPrice.equals(that.standingPrice);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + startDate.hashCode();
        result = 31 * result + saleFigures.hashCode();
        result = 31 * result + endDate.hashCode();
        result = 31 * result + event.hashCode();
        result = 31 * result + venue.hashCode();
        result = 31 * result + economicalPrice.hashCode();
        result = 31 * result + standardPrice.hashCode();
        result = 31 * result + vipPrice.hashCode();
        result = 31 * result + standingPrice.hashCode();
        return result;
    }

    public static final class PerformanceBuilder {
        private Long id;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private Event event;
        private Venue venue;
        private Long saleFigures;
        private Long economicalPrice;
        private Long standardPrice;
        private Long vipPrice;
        private Long standingPrice;
        private List<Artist> artists;
        private Floorplan floorplan;

        private PerformanceBuilder() {
        }

        public static PerformanceBuilder aPerformance() {
            return new PerformanceBuilder();
        }

        public PerformanceBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public PerformanceBuilder withStartDate(LocalDateTime startDate) {
            this.startDate = startDate;
            return this;
        }

        public PerformanceBuilder withEndDate(LocalDateTime endDate) {
            this.endDate = endDate;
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

        public PerformanceBuilder withSaleFigures(Long saleFigures) {
            this.saleFigures = saleFigures;
            return this;
        }

        public PerformanceBuilder withEconomicalPrice(Long economicalPrice) {
            this.economicalPrice = economicalPrice;
            return this;
        }

        public PerformanceBuilder withStandardPrice(Long standardPrice) {
            this.standardPrice = standardPrice;
            return this;
        }

        public PerformanceBuilder withVipPrice(Long vipPrice) {
            this.vipPrice = vipPrice;
            return this;
        }

        public PerformanceBuilder withStandingPrice(Long standingPrice) {
            this.standingPrice = standingPrice;
            return this;
        }

        public PerformanceBuilder withArtists(List<Artist> artists) {
            this.artists = artists;
            return this;
        }

        public PerformanceBuilder withFloorplan(Floorplan floorplan) {
            this.floorplan = floorplan;
            return this;
        }

        public Performance build() {
            Performance performance = new Performance();
            performance.setId(id);
            performance.setStartDate(startDate);
            performance.setEndDate(endDate);
            performance.setEvent(event);
            performance.setVenue(venue);
            performance.setEconomicalPrice(economicalPrice);
            performance.setStandardPrice(standardPrice);
            performance.setVipPrice(vipPrice);
            performance.setStandingPrice(standingPrice);
            performance.setSaleFigures(saleFigures);
            performance.setArtists(artists);
            performance.setFloorplan(floorplan);
            if (startDate != null && endDate != null) {
                performance.setDuration(
                    java.time.Duration.between(startDate, endDate).toMinutes()
                );
            }

            return performance;
        }
    }


}
