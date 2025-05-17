package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Represents a floorplan which contains a list of seats.
 */
@Entity
@Table(name = "floorplan")
public class Floorplan {

    /**
     * A unique ID to identify the floorplan.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    /**
     * The name of the floorplan.
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * The list of seats that belong to this floorplan.
     */
    @OneToMany(mappedBy = "floorplan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats;

    /**
     * The default constructor for a floorplan.
     */
    public Floorplan() {
    }

    /**
     * Gets the ID of this floorplan.
     *
     * @return the floorplan ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the ID of this floorplan.
     *
     * @param id the new ID of the floorplan
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the name of this floorplan.
     *
     * @return the name of the floorplan
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this floorplan.
     *
     * @param name the new name of the floorplan
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the list of seats associated with this floorplan.
     *
     * @return the list of seats
     */
    public List<Seat> getSeats() {
        return seats;
    }

    /**
     * Sets the list of seats for this floorplan.
     *
     * @param seats the new list of seats
     */
    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    @Override
    public String toString() {
        return "Floorplan{"
            + "id=" + id
            + ", name='" + name + '\''
            + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Floorplan)) {
            return false;
        }

        Floorplan that = (Floorplan) o;

        if (!id.equals(that.id)) {
            return false;
        }
        if (!name.equals(that.name)) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + name.hashCode();
        return result;
    }

    /**
     * Builder class for constructing Floorplan objects.
     */
    public static final class FloorplanBuilder {
        private Long id;
        private String name;
        private List<Seat> seats;

        private FloorplanBuilder() {
        }

        /**
         * Initializes a new FloorplanBuilder.
         *
         * @return a new builder instance
         */
        public static FloorplanBuilder aFloorplan() {
            return new FloorplanBuilder();
        }

        /**
         * Sets the ID for the floorplan.
         *
         * @param id the floorplan ID
         * @return the builder instance
         */
        public FloorplanBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the name for the floorplan.
         *
         * @param name the floorplan name
         * @return the builder instance
         */
        public FloorplanBuilder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the list of seats for the floorplan.
         *
         * @param seats the list of seats
         * @return the builder instance
         */
        public FloorplanBuilder withSeats(List<Seat> seats) {
            this.seats = seats;
            return this;
        }

        /**
         * Builds and returns a new Floorplan object.
         *
         * @return the constructed Floorplan object
         */
        public Floorplan build() {
            Floorplan floorplan = new Floorplan();
            floorplan.setId(id);
            floorplan.setName(name);
            floorplan.setSeats(seats);
            return floorplan;
        }
    }
}
