package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;

import java.util.List;

/**
 * Represents an artist with details such as firstname, lastname, bandname, and stagename.
 */
@Entity
@Table(name = "artists")
public class Artist {

    /**
     * A unique ID to identify a specific artist.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The artist's first name.
     */
    @Column(nullable = false)
    private String firstName;

    /**
     * The artist's last name.
     */
    @Column(nullable = false)
    private String lastName;

    /**
     * The name of the band the artist is part of.
     * Nullable if the artist is not in a band.
     */
    @Column(nullable = true)
    private String bandName;

    /**
     * The stage name of the artist.
     * Nullable if the artist performs under their real name.
     */
    @Column(nullable = true)
    private String stageName;

    /**
     * Represents the many-to-many relationship between artists and events.
     */
    @ManyToMany
    @JoinTable(
        name = "artist_event",
        joinColumns = @JoinColumn(name = "artist_id"),
        inverseJoinColumns = @JoinColumn(name = "event_id")
    )
    private List<Event> events;

    // Getters and Setters

    /**
     * Gets the unique ID of the artist.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique ID of the artist.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the artist's first name.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the artist's first name.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the artist's last name.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the artist's last name.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the band name the artist is associated with.
     */
    public String getBandName() {
        return bandName;
    }

    /**
     * Sets the band name the artist is associated with.
     */
    public void setBandName(String bandName) {
        this.bandName = bandName;
    }

    /**
     * Gets the artist's stage name.
     */
    public String getStageName() {
        return stageName;
    }

    /**
     * Sets the artist's stage name.
     */
    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    /**
     * Gets the list of events the artist is performing in.
     */
    public List<Event> getEvents() {
        return events;
    }

    /**
     * Sets the list of events the artist is performing in.
     */
    public void setEvents(List<Event> events) {
        this.events = events;
    }
}
