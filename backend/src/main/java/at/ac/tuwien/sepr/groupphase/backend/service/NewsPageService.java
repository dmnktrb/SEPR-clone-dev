package at.ac.tuwien.sepr.groupphase.backend.service;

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
    NewsPage publishNewsPage(NewsPage newsPage);

    /**
     * Gets all the newspages a user has not read yet.
     *
     * @param readIds all the ids of the newspages the user has already red.
     * @return a list of newspages that the user has not read yet.
     */
    List<NewsPage> findUnread(Long[] readIds);
}
