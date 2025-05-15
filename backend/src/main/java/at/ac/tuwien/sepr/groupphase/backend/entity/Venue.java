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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    /**
     * The name of the location of the venue.
     */
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String zipCode;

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
    public String getName() {
        return name;
    }

    /**
     * A setter for the location name of the venue.
     *
     * @param locationName the new location name of the venue
     */
    public void setName(String locationName) {
        this.name = locationName;
    }

    /**
     * A getter for the street of the venue.
     *
     * @return the street of the venue
     */
    public String getStreet() {
        return street;
    }

    /**
     * A setter for the street of the venue.
     *
     * @param street the new street
     */
    public void setStreet(String street) {
        this.street = street;
    }

    /**
     * A getter for the house number of the venue.

    /**
     * A getter for the city of the venue.
     *
     * @return the city of the venue
     */
    public String getCity() {
        return city;
    }

    /**
     * A setter for the city of the venue.
     *
     * @param city the new city
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * A getter for the country of the venue.
     *
     * @return the country of the venue
     */
    public String getCountry() {
        return country;
    }

    /**
     * A setter for the country of the venue.
     *
     * @param country the new country
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * A getter for the ZIP code of the venue.
     *
     * @return the ZIP code of the venue
     */
    public String getZipCode() {
        return zipCode;
    }

    /**
     * A setter for the ZIP code of the venue.
     *
     * @param zipCode the new ZIP code
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    @Override
    public String toString() {
        return "Venue{"
            + "id=" + id
            + ", locationName='" + name + '\''
            + ", Street='" + street + '\''
            + ", City='" + city + '\''
            + ", Country='" + country + '\''
            + ", zipCode=" + zipCode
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
        return name != null ? name.equals(venue.name) : venue.name == null;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + (name != null ? name.hashCode() : 0);
        return result;
    }

    public static final class VenueBuilder {
        private Long id;
        private String name;
        private String street;
        private String city;
        private String country;
        private String zipCode;

        private VenueBuilder() {}

        public static VenueBuilder aVenue() {
            return new VenueBuilder();
        }

        public VenueBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public VenueBuilder withName(String locationName) {
            this.name = locationName;
            return this;
        }

        public VenueBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public VenueBuilder withCity(String city) {
            this.city = city;
            return this;
        }

        public VenueBuilder withCountry(String country) {
            this.country = country;
            return this;
        }

        public VenueBuilder withZipCode(String zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public Venue build() {
            Venue venue = new Venue();
            venue.setId(id);
            venue.setName(name);
            venue.setStreet(street);
            venue.setCity(city);
            venue.setCountry(country);
            venue.setZipCode(zipCode);
            return venue;
        }
    }
}
