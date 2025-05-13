package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;


import java.util.List;

/**
 * Represents an artist with details such as first name, last name, band name, and artist name.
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
     * Can be null for bands
     */
    @Column(nullable = true)
    private String firstName;

    /**
     * The artist's last name.
     */
    @Column(nullable = true)
    private String lastName;

    /**
     * The name of the band the artist is associated with.
     * Nullable if the artist is a solo performer or if it is already a band.
     */
    @Column(nullable = true)
    private String bandName;

    /**
     * The public or stage name of the artist.
     * If the artist uses his real name it should also be his artistName
     */
    @Column(nullable = false)
    private String artistName;

    /**
     * The list of events this artist is participating in.
     * Represents a many-to-many relationship.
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
     *
     * @return the ID of the artist
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique ID of the artist.
     *
     * @param id the ID to assign
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the first name of the artist.
     *
     * @return the first name of the artist
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name of the artist.
     *
     * @param firstName the first name to assign
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the last name of the artist.
     *
     * @return the last name of the artist
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name of the artist.
     *
     * @param lastName the last name to assign
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the band name the artist is affiliated with.
     *
     * @return the band name, or null if solo
     */
    public String getBandName() {
        return bandName;
    }

    /**
     * Sets the band name for the artist.
     *
     * @param bandName the band name to assign
     */
    public void setBandName(String bandName) {
        this.bandName = bandName;
    }

    /**
     * Gets the artist's public or stage name.
     *
     * @return the artist name
     */
    public String getArtistName() {
        return artistName;
    }

    /**
     * Sets the artist's public or stage name.
     *
     * @param artistName the name to assign
     */
    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }

    /**
     * Gets the list of events the artist is part of.
     *
     * @return list of events
     */
    public List<Event> getEvents() {
        return events;
    }

    /**
     * Sets the list of events the artist is associated with.
     *
     * @param events the list of events to assign
     */
    public void setEvents(List<Event> events) {
        this.events = events;
    }

    public static final class ArtistBuilder {
        private Long id;
        private String firstName;
        private String lastName;
        private String bandName;
        private String artistName;
        private List<Event> events;

        private ArtistBuilder() {
        }

        public static ArtistBuilder anArtist() {
            return new ArtistBuilder();
        }

        public ArtistBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public ArtistBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public ArtistBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public ArtistBuilder withBandName(String bandName) {
            this.bandName = bandName;
            return this;
        }

        public ArtistBuilder withArtistName(String artistName) {
            this.artistName = artistName;
            return this;
        }

        public ArtistBuilder withEvents(List<Event> events) {
            this.events = events;
            return this;
        }

        public Artist build() {
            Artist artist = new Artist();
            artist.setId(id);
            artist.setFirstName(firstName);
            artist.setLastName(lastName);
            artist.setBandName(bandName);
            artist.setArtistName(artistName);
            artist.setEvents(events);
            return artist;
        }
    }
}

