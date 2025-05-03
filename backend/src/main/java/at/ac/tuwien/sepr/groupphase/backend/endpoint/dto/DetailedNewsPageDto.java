package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDateTime;
import java.util.Objects;

public class DetailedNewsPageDto extends SimpleNewsPageDto {

    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DetailedNewsPageDto that)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        return Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), text);
    }

    @Override
    public String toString() {
        return "DetailedNewsPageDto{"
            + "text='" + text + '\''
            + '}';
    }


    public static final class DetailedNewsPageDtoBuilder {
        private Long id;
        private LocalDateTime publishedAt;
        private String text;
        private String title;
        private String summary;

        private DetailedNewsPageDtoBuilder() {
        }

        public static DetailedNewsPageDtoBuilder aDetailedMessageDto() {
            return new DetailedNewsPageDtoBuilder();
        }

        public DetailedNewsPageDtoBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public DetailedNewsPageDtoBuilder withPublishedAt(LocalDateTime publishedAt) {
            this.publishedAt = publishedAt;
            return this;
        }

        public DetailedNewsPageDtoBuilder withText(String text) {
            this.text = text;
            return this;
        }

        public DetailedNewsPageDtoBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        public DetailedNewsPageDtoBuilder withSummary(String summary) {
            this.summary = summary;
            return this;
        }

        public DetailedNewsPageDto build() {
            DetailedNewsPageDto detailedNewsPageDto = new DetailedNewsPageDto();
            detailedNewsPageDto.setId(id);
            detailedNewsPageDto.setPublishedAt(publishedAt);
            detailedNewsPageDto.setText(text);
            detailedNewsPageDto.setTitle(title);
            detailedNewsPageDto.setSummary(summary);
            return detailedNewsPageDto;
        }
    }
}