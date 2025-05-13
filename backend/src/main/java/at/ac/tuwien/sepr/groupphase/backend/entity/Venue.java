package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * Represents a floor plan with seats and a location name.
 */
@Entity
@Table(name = "venue")
public class Venue {

    /**
     * A unique ID to identify the venue.
     */
    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    /**
     * The name of the location of the venue.
     */
    @Column(nullable = false)
    private String locationName;

    @OneToMany(mappedBy = "venue", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats;

    /**
     * The default constructor for a venue.
     */
    public Venue() {}

    /**
     * A getter for the ID of the venue.
     *
     * @return the ID of the venue
     */
    public Long getId() {
        return id;
    }

    /**
     * A setter for the id of this venue.
     *
     * @param id the new id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get seats of venue.
     *
     * @return seats of venue
     */
    public List<Seat> getSeats() {
        return seats;
    }

    /**
     * Set seats for venue.
     *
     * @param seats to be set
     */
    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    /**
     * A getter for the location name of the venue.
     *
     * @return the location name of the venue
     */
    public String getLocationName() {
        return locationName;
    }

    /**
     * A setter for the location name of the venue.
     *
     * @param locationName the new location name of the venue
     */
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    @Override
    public String toString() {
        return "Venue{"
            + "id=" + id
            + ", locationName='" + locationName + '\''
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

        Venue venue = (Venue) o;

        if (!id.equals(venue.id)) {
            return false;
        }
        return locationName != null ? locationName.equals(venue.locationName) : venue.locationName == null;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + (locationName != null ? locationName.hashCode() : 0);
        return result;
    }

    public static final class VenueBuilder {
        private Long id;
        private String locationName;

        private VenueBuilder() {}

        public static VenueBuilder aVenue() {
            return new VenueBuilder();
        }

        public VenueBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public VenueBuilder withLocationName(String locationName) {
            this.locationName = locationName;
            return this;
        }

        public Venue build() {
            Venue venue = new Venue();
            venue.setId(id);
            venue.setLocationName(locationName);
            return venue;
        }
    }
}
