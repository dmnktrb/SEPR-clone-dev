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
     * Find all message entries ordered by published at date (descending).
     *
     * @return ordered list of al message entries
     */
    List<NewsPage> findAllByOrderByPublishedAtDesc();

    NewsPage findNewsPageById(Long id);

    @Query("SELECT DISTINCT n FROM NewsPage n LEFT JOIN FETCH n.images")
    List<NewsPage> findAllWithImages();

    @Query("SELECT n FROM NewsPage n LEFT JOIN FETCH n.images WHERE n.id = :id")
    Optional<NewsPage> findByIdWithImages(@Param("id") Long id);

    @Query("SELECT n FROM NewsPage n LEFT JOIN FETCH n.images LEFT JOIN FETCH n.events WHERE n.id = :id")
    Optional<NewsPage> findByIdWithImagesAndEvents(@Param("id") Long id);


}
