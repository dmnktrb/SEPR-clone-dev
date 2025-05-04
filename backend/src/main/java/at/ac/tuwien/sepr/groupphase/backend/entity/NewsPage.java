package at.ac.tuwien.sepr.groupphase.backend.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

@Entity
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

    @Column(nullable = true, length = 255)
    private String fileType;

    @Lob
    @Column(nullable = true)
    private byte[] data;

    // Getter und Setter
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

    // Builder-Klasse für NewsPage
    public static final class NewsPageBuilder {
        private Long id;
        private LocalDateTime publishedAt;
        private String title;
        private String summary;
        private String text;

        private NewsPageBuilder() {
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

        public NewsPage build() {
            NewsPage newsPage = new NewsPage();
            newsPage.setId(id);
            newsPage.setPublishedAt(publishedAt);
            newsPage.setTitle(title);
            newsPage.setSummary(summary);
            newsPage.setText(text);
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
