package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.sql.Blob;

/**
 * DTO representing a single event for the top sold chart.
 */
public record EventTop10SingleDto(
    Long eventId,
    String title,
    byte[] image,
    String mediaType,
    Long saleFigures
) {}

