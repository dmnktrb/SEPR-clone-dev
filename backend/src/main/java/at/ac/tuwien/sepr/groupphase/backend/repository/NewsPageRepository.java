package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsPageRepository extends JpaRepository<NewsPage, Long> {

    /**
     * Find all message entries ordered by published at date (descending).
     *
     * @return ordered list of al message entries
     */
    List<NewsPage> findAllByOrderByPublishedAtDesc();

    NewsPage findNewsPageById(Long id);

    Long id(Long id);
}
