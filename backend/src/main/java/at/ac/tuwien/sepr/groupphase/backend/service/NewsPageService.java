package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;

import java.util.List;

public interface NewsPageService {

    /**
     * Find all message entries ordered by published at date (descending).
     *
     * @return ordered list of al message entries
     */
    List<NewsPage> findAll();


    /**
     * Find a single message entry by id.
     *
     * @param id the id of the message entry
     * @return the message entry
     */
    NewsPage findOne(Long id);

    /**
     * Publish a single newsPage entry.
     *
     * @param newsPage to publish.
     * @return published newsPage entry.
     */
    DetailedNewsPageDto publishNewsPage(DetailedNewsPageDto newsPage);

    List<NewsPage> findAllWithImages();

    NewsPage findOneWithImages(Long id);

    Image findOneById(Long id);

    DetailedNewsPageDto saveChanges(DetailedNewsPageDto newsPageDto, List<Long> saveOldImages);

    void delete(Long id);

    void publishDraft(Long id);

    void deleteImage(Long id);

    BasicEventInfoDto[] getEvents(Long id);

    DetailedNewsPageDto changeImages(DetailedNewsPageDto newsPageDto);

    /**
     * Gets all the newspages a user has not read yet.
     *
     * @param readIds all the ids of the newspages the user has already red.
     * @return a list of newspages that the user has not read yet.
     */
    List<NewsPage> findUnread(Long[] readIds);
}
