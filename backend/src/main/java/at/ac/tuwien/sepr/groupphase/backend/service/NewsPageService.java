package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

public interface NewsPageService {

    /**
     * Retrieves all news pages, ordered by publication date in descending order.
     *
     * @return a list of all NewsPage entities sorted by publish date
     */
    List<NewsPage> findAll();

    /**
     * Retrieves a single NewsPage by its ID.
     *
     * @param id the ID of the news page
     * @return the NewsPage entity
     * @throws ValidationException if the ID is invalid or the NewsPage is not found
     */
    NewsPage findOne(Long id) throws ValidationException;

    /**
     * Publishes a new NewsPage.
     *
     * @param newsPage the DTO containing the news page content
     * @return the saved and published NewsPage as a DTO
     * @throws ValidationException if the newsPage data is invalid
     */
    DetailedNewsPageDto publishNewsPage(DetailedNewsPageDto newsPage) throws ValidationException;

    /**
     * Retrieves all NewsPages along with their images.
     *
     * @return a list of NewsPage entities including image relationships
     */
    List<NewsPage> findAllWithImages();

    /**
     * Retrieves a single NewsPage with its associated images.
     *
     * @param id the ID of the NewsPage
     * @return the NewsPage entity including its images
     * @throws ValidationException if the ID is invalid or not found
     */
    NewsPage findOneWithImages(Long id) throws ValidationException;

    /**
     * Retrieves a single image by its ID.
     *
     * @param id the ID of the image
     * @return the Image entity
     * @throws ValidationException if the ID is invalid or the image is not found
     */
    Image findOneImageLinkedToNewsPageByItsId(Long id) throws ValidationException;

    /**
     * Saves changes made to an existing NewsPage, replacing or retaining images.
     *
     * @param newsPageDto the updated NewsPage DTO
     * @param saveOldImages a list of image IDs to retain
     * @return the updated NewsPage DTO
     * @throws ValidationException if validation fails or update is not possible
     */
    DetailedNewsPageDto saveChanges(DetailedNewsPageDto newsPageDto, List<Long> saveOldImages) throws ValidationException;

    /**
     * Deletes a NewsPage by its ID.
     *
     * @param id the ID of the NewsPage to delete
     * @throws ValidationException if the ID is invalid or not found
     */
    void delete(Long id) throws ValidationException;

    /**
     * Publishes an existing draft NewsPage by setting its published date.
     *
     * @param id the ID of the draft NewsPage
     * @throws ValidationException if the NewsPage is not found or is not a draft
     */
    void publishDraft(Long id) throws ValidationException;

    /**
     * Deletes a specific image by its ID.
     *
     * @param id the ID of the image to delete
     * @throws ValidationException if the image is not found
     */
    void deleteImage(Long id) throws ValidationException;

    /**
     * Retrieves all events linked to a given NewsPage.
     *
     * @param id the ID of the NewsPage
     * @return an array of BasicEventInfoDto for the associated events
     * @throws ValidationException if the NewsPage is not found
     */
    BasicEventInfoDto[] getEvents(Long id) throws ValidationException;

    /**
     * Adds or replaces images for a NewsPage without modifying text or metadata.
     *
     * @param newsPageDto the DTO containing new images and NewsPage ID
     * @return the updated NewsPage DTO with new image references
     * @throws ValidationException if the update fails or the NewsPage is not found
     */
    DetailedNewsPageDto changeImages(DetailedNewsPageDto newsPageDto) throws ValidationException;

    /**
     * Finds all NewsPages that the user has not read yet, based on provided read IDs.
     *
     * @param readIds an array of IDs representing already read NewsPages
     * @return a list of unread NewsPages
     */
    List<NewsPage> findUnread(Long[] readIds);

    /**
     * Finds all newspages that are not declared as a draft.
     *
     * @return a list containing all non-draft newspages as a simplified dto
     */
    List<NewsPageCreationResponseDto> findAllNotDraft();
}
