package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NewsPageRepository extends JpaRepository<NewsPage, Long> {

    /**
     * Finds all news pages ordered by publication date in descending order.
     *
     * @return list of NewsPage entries
     */
    List<NewsPage> findAllByOrderByPublishedAtDesc();

    /**
     * Retrieves all unread news pages, including images and events,
     * ordered by publication date descending.
     *
     * @param readIds list of IDs representing already read news pages
     * @return list of unread NewsPage entries with images and events loaded
     */
    @Query("SELECT DISTINCT np FROM NewsPage np LEFT JOIN FETCH np.images LEFT JOIN FETCH np.events WHERE np.id NOT IN :readIds AND np.isDraft IS FALSE ORDER BY np.publishedAt DESC")
    List<NewsPage> findUnreadWithImagesAndEvents(@Param("readIds") List<Long> readIds);

    /**
     * Finds a NewsPage entity by its ID.
     *
     * @param id the ID of the news page
     * @return the corresponding NewsPage entity
     */
    NewsPage findNewsPageById(Long id);

    /**
     * Retrieves all NewsPage entities with their associated images pre-fetched.
     *
     * @return list of NewsPages with images
     */
    @Query("SELECT DISTINCT n FROM NewsPage n LEFT JOIN FETCH n.images")
    List<NewsPage> findAllWithImages();

    /**
     * Retrieves a NewsPage by ID with its images pre-fetched.
     *
     * @param id the ID of the news page
     * @return optional NewsPage with images
     */
    @Query("SELECT n FROM NewsPage n LEFT JOIN FETCH n.images WHERE n.id = :id")
    Optional<NewsPage> findByIdWithImages(@Param("id") Long id);

    /**
     * Retrieves a NewsPage by ID with its images and linked events pre-fetched.
     *
     * @param id the ID of the news page
     * @return optional NewsPage with images and events
     */
    @Query("SELECT n FROM NewsPage n LEFT JOIN FETCH n.images LEFT JOIN FETCH n.events WHERE n.id = :id")
    Optional<NewsPage> findByIdWithImagesAndEvents(@Param("id") Long id);

    Long id(Long id);

    @Query("SELECT DISTINCT np FROM NewsPage np "
        + "LEFT JOIN FETCH np.images "
        + "LEFT JOIN FETCH np.events "
        + "WHERE np.isDraft = false")
    List<NewsPage> findByIsDraftIsFalseWithRelations();

}
