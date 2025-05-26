package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import com.fasterxml.jackson.annotation.JsonFormat;


import java.time.LocalDateTime;

public class SimplePerformanceDto {
    Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime date;

    private LocalDateTime endDate;

    private MinimalEventInfoDto event;

    private String venue;

    private String floorplanName;

    private Long economicalPrice;

    private Long standardPrice;

    private Long vipPrice;

    private Long standingPrice;

    public Long getEconomicalPrice() {
        return economicalPrice;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public void setEconomicalPrice(Long economicalPrice) {
        this.economicalPrice = economicalPrice;
    }

    public Long getStandardPrice() {
        return standardPrice;
    }

    public void setStandardPrice(Long standardPrice) {
        this.standardPrice = standardPrice;
    }

    public Long getVipPrice() {
        return vipPrice;
    }

    public void setVipPrice(Long vipPrice) {
        this.vipPrice = vipPrice;
    }

    public Long getStandingPrice() {
        return standingPrice;
    }

    public void setStandingPrice(Long standingPrice) {
        this.standingPrice = standingPrice;
    }



    /**
     * Getter for the ID of the performance.
     *
     * @return the ID of this performance
     */
    public Long getId() {
        return id;
    }

    /**
     * Getter for the date of the performance.
     *
     * @return the date of this performance
     */
    public LocalDateTime getDate() {
        return date;
    }


    /**
     * Setter for the ID of the performance.
     *
     * @param id the new id of this performance
     */
    public void setId(long id) {
        this.id = id;
    }

    public void setFloorplanName(String floorplanName) {
        this.floorplanName = floorplanName;
    }

    public String getFloorplanName() {
        return floorplanName;
    }

    /**
     * Setter for the date of the performance.
     *
     * @param date the new date of this performance
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public MinimalEventInfoDto getEvent() {
        return event;
    }

    public void setEvent(MinimalEventInfoDto event) {
        this.event = event;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getVenue() {
        return venue;
    }

    @Override
    public String toString() {
        return "id: " + id + ", date: " + date;
    }

}
