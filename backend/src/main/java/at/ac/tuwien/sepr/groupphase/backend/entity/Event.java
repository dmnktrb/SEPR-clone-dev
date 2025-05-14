package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.Category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

/**
 * Represents an event with details such as name, artist, category, and description.
 */
@Entity
@Table(name = "event")
public class Event {

    /**
     * A unique ID to identify a specific event.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the event.
     */
    @Column(nullable = false)
    private String name;

    /**
     * The artist performing at the event.
     */
    @Column(nullable = false)
    private String artist;

    /**
     * The category of the event.
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    /**
     * A brief description of the event.
     */
    @Column(nullable = false)
    private String description;

    /**
     * An image of the event.
     */
    @Column(nullable = false)
    private byte[] image;

    // Constructors, getters and setters

    public Event() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public byte[] getImage() {
        return this.image;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Event{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", artist='" + artist + '\''
            + ", category=" + category
            + ", description='" + description + '\''
            + '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, artist, category, description);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Event event = (Event) o;
        return Objects.equals(id, event.id)
            && Objects.equals(name, event.name)
            && Objects.equals(artist, event.artist)
            && category == event.category
            && Objects.equals(description, event.description);
    }

    public static final class EventBuilder {
        private Long id;
        private String name;
        private String artist;
        private Category category;
        private String description;

        private EventBuilder() {}

        public static EventBuilder anEvent() {
            return new EventBuilder();
        }

        public EventBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public EventBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public EventBuilder withArtist(String artist) {
            this.artist = artist;
            return this;
        }

        public EventBuilder withCategory(Category category) {
            this.category = category;
            return this;
        }

        public EventBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public Event build() {
            Event event = new Event();
            event.setId(id);
            event.setName(name);
            event.setArtist(artist);
            event.setCategory(category);
            event.setDescription(description);
            return event;
        }
    }
}
