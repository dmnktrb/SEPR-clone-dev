package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.Category;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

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

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private int duration;

    @JsonIgnore
    @ManyToMany(mappedBy = "events")
    private Set<NewsPage> newsPages = new HashSet<>();

    // Constructors, getters and setters

    public Event() {

    }

    public Set<NewsPage> getNewsPages() {
        return this.newsPages;
    }

    public void setNewsPages(Set<NewsPage> newsPages) {
        this.newsPages = newsPages;
    }

    public void addNewsPage(NewsPage newspage) {
        this.newsPages.add(newspage);
    }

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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }


    @Override
    public String toString() {
        return "Event{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", artist='" + artist + '\''
            + ", category=" + category
            + ", description='" + description + '\''
            + ", date='" + date + '\''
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
        private LocalDate date;
        private int duration;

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

        public EventBuilder withDate(LocalDate date) {
            this.date = date;
            return this;
        }

        public EventBuilder withDuration(int duration) {
            this.duration = duration;
            return this;
        }


        public Event build() {
            Event event = new Event();
            event.setId(id);
            event.setName(name);
            event.setArtist(artist);
            event.setCategory(category);
            event.setDescription(description);
            event.setDate(date);
            event.setDuration(duration);
            return event;
        }
    }
}
