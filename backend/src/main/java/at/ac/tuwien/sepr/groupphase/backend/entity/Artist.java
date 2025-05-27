package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToMany;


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
     * Can be null for bands.
     */
    @Column(nullable = true)
    private String firstName;

    /**
     * The artist's last name.
     * Can be null for bands.
     */
    @Column(nullable = true)
    private String lastName;

    /**
     * The public or stage name of the artist.
     * If the artist uses his real name it should also be his artistName.
     */
    @Column(nullable = false, unique = true)
    private String artistName;

    /**
     * The list of events this artist is participating in.
     * Represents a many-to-many relationship.
     */
    @ManyToMany(mappedBy = "artists")
    private List<Performance> performances;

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
    public List<Performance> getPerformances() {
        return performances;
    }

    /**
     * Sets the list of events the artist is associated with.
     *
     * @param performances the list of events to assign
     */
    public void setPerformances(List<Performance> performances) {
        this.performances = performances;
    }

    // Builder implementation
    public static class ArtistBuilder {
        private Long id;
        private String firstName;
        private String lastName;
        private String artistName;
        private List<Performance> performances;

        public static ArtistBuilder anArtist() {
            return new ArtistBuilder();
        }

        public ArtistBuilder() {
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


        public ArtistBuilder withArtistName(String artistName) {
            this.artistName = artistName;
            return this;
        }

        public ArtistBuilder withPerformances(List<Performance> performances) {
            this.performances = performances;
            return this;
        }

        public Artist build() {
            Artist artist = new Artist();
            artist.setId(id);
            artist.setFirstName(firstName);
            artist.setLastName(lastName);
            artist.setArtistName(artistName);
            artist.setPerformances(performances);

            return artist;
        }
    }
}
