package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;

public class NewsPageCreationResponseDto {

    private Long id;
    private String title;
    private String summary;
    private String text;
    private boolean isDraft;
    private Long[] imageIds;
    private Long[] eventIds;
    private LocalDateTime publishedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isDraft() {
        return isDraft;
    }

    public void setDraft(boolean draft) {
        isDraft = draft;
    }

    public Long[] getImageIds() {
        return imageIds;
    }

    public void setImageIds(Long[] imageIds) {
        this.imageIds = imageIds;
    }

    public Long[] getEventIds() {
        return eventIds;
    }

    public void setEventIds(Long[] eventIds) {
        this.eventIds = eventIds;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public static final class Builder {
        private final NewsPageCreationResponseDto instance;

        public Builder() {
            instance = new NewsPageCreationResponseDto();
        }

        public Builder withId(Long id) {
            instance.setId(id);
            return this;
        }

        public Builder withTitle(String title) {
            instance.setTitle(title);
            return this;
        }

        public Builder withSummary(String summary) {
            instance.setSummary(summary);
            return this;
        }

        public Builder withText(String text) {
            instance.setText(text);
            return this;
        }

        public Builder withDraft(boolean draft) {
            instance.setDraft(draft);
            return this;
        }

        public Builder withImageIds(Long[] imageIds) {
            instance.setImageIds(imageIds);
            return this;
        }

        public Builder withEventIds(Long[] eventIds) {
            instance.setEventIds(eventIds);
            return this;
        }

        public Builder withPublishedAt(LocalDateTime publishedAt) {
            instance.setPublishedAt(publishedAt);
            return this;
        }

        public NewsPageCreationResponseDto build() {
            return instance;
        }
    }
}
