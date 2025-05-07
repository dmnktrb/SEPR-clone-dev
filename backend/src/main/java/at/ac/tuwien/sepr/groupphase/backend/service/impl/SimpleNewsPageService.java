package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class SimpleNewsPageService implements NewsPageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsPageRepository newsPageRepository;

    public SimpleNewsPageService(NewsPageRepository newsPageRepository) {
        this.newsPageRepository = newsPageRepository;
    }

    @Override
    public List<NewsPage> findAll() {
        LOGGER.debug("Find all messages");
        return newsPageRepository.findAllByOrderByPublishedAtDesc();
    }

    @Override
    public NewsPage findOne(Long id) {
        LOGGER.debug("Find message with id {}", id);
        Optional<NewsPage> message = newsPageRepository.findById(id);
        if (message.isPresent()) {
            return message.get();
        } else {
            throw new NotFoundException(String.format("Could not find message with id %s", id));
        }
    }

    @Override
    public NewsPage publishNewsPage(NewsPage newsPage) {
        LOGGER.debug("Publish new newsPage {}", newsPage);
        newsPage.setPublishedAt(LocalDateTime.now());
        return newsPageRepository.save(newsPage);
    }

    @Override
    public List<NewsPage> findUnread(Long[] readIds) {
        LOGGER.debug("Find unread newsPages that dont match ids {}", (Object[]) readIds);
        return newsPageRepository.findAllByOrderByPublishedAtDesc().stream()
            .filter(news -> !Arrays.asList(readIds).contains(news.getId()))
            .toList();
    }

}
