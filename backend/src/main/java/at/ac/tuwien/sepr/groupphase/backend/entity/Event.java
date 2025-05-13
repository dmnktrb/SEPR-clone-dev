package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "event")
public class Event {

    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToMany(mappedBy = "events")
    private List<Artist> artists;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private int duration;

    @Column(nullable = false)
    private String venue;

    @Column(nullable = false)
    private String stageName;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Performance> performances;

    @Column(nullable = false)
    private boolean draft;

    public Event() {}

    // Getters and setters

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

    public List<Artist> getArtists() {
        return artists;
    }

    public void setArtists(List<Artist> artists) {
        this.artists = artists;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public List<Performance> getPerformances() {
        return performances;
    }

    public void setPerformances(List<Performance> performances) {
        this.performances = performances;
    }

    public boolean isDraft() {
        return draft;
    }

    public void setDraft(boolean draft) {
        this.draft = draft;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Event event)) {
            return false;
        }
        return duration == event.duration
            && Objects.equals(id, event.id)
            && Objects.equals(name, event.name)
            && Objects.equals(artists, event.artists)
            && category == event.category
            && Objects.equals(description, event.description)
            && Objects.equals(startDate, event.startDate)
            && Objects.equals(endDate, event.endDate)
            && Objects.equals(venue, event.venue)
            && Objects.equals(stageName, event.stageName)
            && Objects.equals(performances, event.performances);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, artists, category, description, startDate, endDate, duration, venue, stageName, performances);
    }

    @Override
    public String toString() {
        return "Event{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", category=" + category
            + ", description='" + description + '\''
            + ", startDate=" + startDate
            + ", endDate=" + endDate
            + ", duration=" + duration
            + ", venue='" + venue + '\''
            + ", stageName='" + stageName + '\''
            + ", artists=" + artists
            + ", performances=" + performances
            + ", draft=" + draft
            + '}';
    }

    public static final class EventBuilder {
        private Long id;
        private String name;
        private List<Artist> artists;
        private Category category;
        private String description;
        private LocalDate startDate;
        private LocalDate endDate;
        private int duration;
        private String venue;
        private String stageName;
        private List<Performance> performances;
        private boolean draft;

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

        public EventBuilder withArtists(List<Artist> artists) {
            this.artists = artists;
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

        public EventBuilder withStartDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public EventBuilder withEndDate(LocalDate endDate) {
            this.endDate = endDate;
            return this;
        }

        public EventBuilder withDuration(int duration) {
            this.duration = duration;
            return this;
        }

        public EventBuilder withVenue(String venue) {
            this.venue = venue;
            return this;
        }

        public EventBuilder withStageName(String stageName) {
            this.stageName = stageName;
            return this;
        }

        public EventBuilder withPerformances(List<Performance> performances) {
            this.performances = performances;
            return this;
        }

        public EventBuilder withDraft(boolean draft) {
            this.draft = draft;
            return this;
        }

        public Event build() {
            Event event = new Event();
            event.setId(id);
            event.setName(name);
            event.setArtists(artists);
            event.setCategory(category);
            event.setDescription(description);
            event.setStartDate(startDate);
            event.setEndDate(endDate);
            event.setDuration(duration);
            event.setVenue(venue);
            event.setStageName(stageName);
            event.setPerformances(performances);
            event.setDraft(draft);
            return event;
        }
    }
}
