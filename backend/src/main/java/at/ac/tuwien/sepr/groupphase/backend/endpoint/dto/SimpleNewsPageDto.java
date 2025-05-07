package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.Objects;

public class SimpleNewsPageDto {


    private Long id;

    private LocalDateTime publishedAt;

    private String title;

    private String summary;

    private boolean isDraf;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean getIsDraft() {
        return isDraf;
    }

    public void setIsDraft(boolean isDraft) {
        this.isDraf = isDraft;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SimpleNewsPageDto that)) {
            return false;
        }
        return Objects.equals(id, that.id)
            && Objects.equals(publishedAt, that.publishedAt)
            && Objects.equals(title, that.title)
            && Objects.equals(summary, that.summary)
            && Objects.equals(isDraf, that.isDraf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, publishedAt, title, summary, isDraf);
    }

    @Override
    public String toString() {
        return "SimpleNewsPageDto{"
            + "id=" + id
            + ", publishedAt=" + publishedAt
            + ", title='" + title + '\''
            + ", summary='" + summary + '\''
            + ", isDraft=" + isDraf + '\''
            + '}';
    }


    public static final class SimpleNewsPageDtoBuilder {
        private Long id;
        private LocalDateTime publishedAt;
        private String title;
        private String summary;
        private boolean isDraft;

        private SimpleNewsPageDtoBuilder() {
        }

        public static SimpleNewsPageDtoBuilder aSimpleMessageDto() {
            return new SimpleNewsPageDtoBuilder();
        }

        public SimpleNewsPageDtoBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public SimpleNewsPageDtoBuilder withPublishedAt(LocalDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public SimpleNewsPageDtoBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        public SimpleNewsPageDtoBuilder withSummary(String summary) {
            this.summary = summary;
            return this;
        }

        public SimpleNewsPageDtoBuilder withIsDraft(boolean isDraft) {
            this.isDraft = isDraft;
            return this;
        }

        public SimpleNewsPageDto build() {
            SimpleNewsPageDto simpleNewsPageDto = new SimpleNewsPageDto();
            simpleNewsPageDto.setId(id);
            simpleNewsPageDto.setPublishedAt(publishedAt);
            simpleNewsPageDto.setTitle(title);
            simpleNewsPageDto.setSummary(summary);
            simpleNewsPageDto.setIsDraft(isDraft);
            return simpleNewsPageDto;
        }
    }
}