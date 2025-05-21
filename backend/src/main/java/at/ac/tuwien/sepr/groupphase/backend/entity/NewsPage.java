package at.ac.tuwien.sepr.groupphase.backend.entity;

import java.sql.Blob;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;

import javax.imageio.stream.ImageInputStream;

@Entity
@Table(name = "newspage")
public class NewsPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "published_at")
    private LocalDateTime publishedAt;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(nullable = false, length = 10000)
    private String text;

    @OneToMany(mappedBy = "newsPage", cascade = {CascadeType.ALL}, orphanRemoval = true)
    @JsonManagedReference
    private List<Image> images = new ArrayList<>();

    @Column(nullable = false)
    private boolean isDraft;

    @ManyToMany
    @JoinTable(
        name = "newspage_event",
        joinColumns = @JoinColumn(name = "newspage_id"),
        inverseJoinColumns = @JoinColumn(name = "event_id")
    )
    private Set<Event> events = new HashSet<>();

    // Getter und Setter

    public Set<Event> getEvents() {
        return events;
    }

    public void setEvents(Set<Event> events) {
        this.events = events;
    }

    public List<Image> getImages() {
        return images;
    }

    public void setImages(List<Image> images) {
        this.images = images;
    }

    public boolean getIsDraft() {
        return isDraft;
    }

    public void setIsDraft(boolean isDraft) {
        this.isDraft = isDraft;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public static final class NewsPageBuilder {
        private Long id;
        private LocalDateTime publishedAt;
        private String title;
        private String summary;
        private String text;
        private boolean isDraft;
        private List<Image> images;

        public NewsPageBuilder() {
        }

        public static NewsPageBuilder aNewsPage() {
            return new NewsPageBuilder();
        }

        public NewsPageBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public NewsPageBuilder withPublishedAt(LocalDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public NewsPageBuilder withIsDraft(boolean isDraft) {
            this.isDraft = isDraft;
            return this;
        }

        public NewsPageBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        public NewsPageBuilder withSummary(String summary) {
            this.summary = summary;
            return this;
        }

        public NewsPageBuilder withText(String text) {
            this.text = text;
            return this;
        }

        public NewsPageBuilder withImages(List<Image> images) {
            this.images = images;
            return this;
        }

        public NewsPage build() {
            NewsPage newsPage = new NewsPage();
            newsPage.setId(id);
            newsPage.setPublishedAt(publishedAt);
            newsPage.setTitle(title);
            newsPage.setSummary(summary);
            newsPage.setText(text);
            newsPage.setIsDraft(isDraft);
            newsPage.setImages(images);
            return newsPage;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NewsPage newsPage)) {
            return false;
        }
        return Objects.equals(id, newsPage.id)
            && Objects.equals(publishedAt, newsPage.publishedAt)
            && Objects.equals(title, newsPage.title)
            && Objects.equals(summary, newsPage.summary)
            && Objects.equals(text, newsPage.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, publishedAt, title, summary, text);
    }

    @Override
    public String toString() {
        return "NewsPage{"
            + "id=" + id
            + ", publishedAt=" + publishedAt
            + ", title='" + title + '\''
            + ", summary='" + summary + '\''
            + ", text='" + text + '\''
            + '}';
    }
}
