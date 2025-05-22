package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

/**
 * Data Transfer Object (DTO) for responding with event details based on a given artist ID.
 * This DTO is used to send event data to the frontend or API clients.
 */
public class EventResponseDto {

    /** The unique identifier of the event. */
    private Long id;

    /** The title or name of the event. */
    private String title;

    /** The name of the stage where the event is performed. */
    private String categoryName;

    /** The start date of the event, typically in ISO string format. */
    private String beginDate;

    /** The end date of the event, typically in ISO string format. */
    private String endDate;

    private String description;

    private byte[] image;

    private String mediaType;


    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }


    // Getters

    /**
     * Gets the ID of the event.
     *
     * @return event ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets the title of the event.
     *
     * @return event title
     */
    public String getTitle() {
        return title;
    }


    /**
     * Gets the stage name for the event.
     *
     * @return stage name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Gets the beginning date of the event.
     *
     * @return begin date as String
     */
    public String getBeginDate() {
        return beginDate;
    }

    /**
     * Gets the ending date of the event.
     *
     * @return end date as String
     */
    public String getEndDate() {
        return endDate;
    }

    // Setters

    /**
     * Sets the event ID.
     *
     * @param id event ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Sets the title of the event.
     *
     * @param title event title
     */
    public void setTitle(String title) {
        this.title = title;
    }


    /**
     * Sets the name of the stage for the event.
     *
     * @param categoryName stage name
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Sets the beginning date of the event.
     *
     * @param beginDate begin date as String
     */
    public void setBeginDate(String beginDate) {
        this.beginDate = beginDate;
    }

    /**
     * Sets the ending date of the event.
     *
     * @param endDate end date as String
     */
    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
