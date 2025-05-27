package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;


import org.springframework.web.multipart.MultipartFile;

import java.sql.Blob;
import java.util.List;

/**
 * DTO representing all top 10 events for one specific category.
 */
public record EventTop10Dto(
    List<Long> eventIds,
    List<String> titles,
    List<byte[]> imageUrls,
    List<String> mediaType,
    List<Long> saleFigures) {
}
