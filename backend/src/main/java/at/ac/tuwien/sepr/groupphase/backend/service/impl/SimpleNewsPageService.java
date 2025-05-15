package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SimpleNewsPageService implements NewsPageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsPageRepository newsPageRepository;
    private final EventRepository eventRepository;
    private final ImageRepository imageRepository;

    public SimpleNewsPageService(NewsPageRepository newsPageRepository, EventRepository eventRepository, ImageRepository imageRepository) {
        this.newsPageRepository = newsPageRepository;
        this.eventRepository = eventRepository;
        this.imageRepository = imageRepository;
    }

    @Override
    public List<NewsPage> findAll() {
        LOGGER.debug("Find all messages");
        return newsPageRepository.findAllByOrderByPublishedAtDesc();
    }

    @Override
    public List<NewsPage> findAllWithImages() {
        return newsPageRepository.findAllWithImages();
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
    public NewsPage findOneWithImages(Long id) {
        LOGGER.info("Find newspage with id {}", id);
        return newsPageRepository.findByIdWithImagesAndEvents(id)
            .orElseThrow(() -> new NotFoundException("Could not find message with id " + id));
    }

    @Override
    @Transactional
    public DetailedNewsPageDto publishNewsPage(DetailedNewsPageDto newsPage) {
        LOGGER.debug("Publish new newsPage {}", newsPage);
        System.out.println("PUBLISHING NEWSPAGE");
        if (newsPage.isDraft()) {
            System.out.println("ADDING YEAR IF DRAFT");
            newsPage.setPublishedAt(LocalDateTime.MAX.minusYears(1));
        } else {
            System.out.println("ADDING DATE IF NO DRAFT");
            newsPage.setPublishedAt(LocalDateTime.now());
        }
        NewsPage saved = newsPageRepository.save(mapForSaving(newsPage));
        System.out.println(saved);
        LOGGER.info("NewsPage saved with id {} and title '{}'", saved.getId(), saved.getTitle());
        return mapForSavingInverse(saved);
    }

    @Override
    public Image findOneById(Long id) {
        System.out.println(imageRepository.findById(id).isEmpty());
        return imageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Image not found with id: " + id));
    }

    @Override
    @Transactional
    public DetailedNewsPageDto saveChanges(DetailedNewsPageDto newsPageDto, List<Long> retainedImageIds) {
        LOGGER.debug("Updating NewsPage with id {}", newsPageDto.getId());

        NewsPage existing = newsPageRepository.findByIdWithImages(newsPageDto.getId())
            .orElseThrow(() -> new NotFoundException("NewsPage not found with id: " + newsPageDto.getId()));

        List<Image> toDelete = existing.getImages().stream()
            .filter(image -> !retainedImageIds.contains(image.getId()))
            .toList();

        LOGGER.info("Deleting {} old images: {}", toDelete.size(),
            toDelete.stream().map(Image::getId).toList());

        imageRepository.deleteAll(toDelete);

        List<Image> retained = existing.getImages().stream()
            .filter(image -> retainedImageIds.contains(image.getId()))
            .toList();

        List<Image> uploaded = newsPageDto.getImages();

        List<Image> allImages = new ArrayList<>();
        allImages.addAll(retained);
        allImages.addAll(uploaded);

        if (newsPageDto.getPublishedAt() == null) {
            newsPageDto.setPublishedAt(LocalDateTime.now());
        }

        newsPageDto.setImages(allImages);
        NewsPage updated = newsPageRepository.save(mapForSaving(newsPageDto));
        newsPageRepository.flush();
        return mapForSavingInverse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOGGER.debug("Deleting NewsPage with id {}", id);
        NewsPage newsPage = newsPageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("NewsPage not found with id: " + id));
        newsPageRepository.delete(newsPage);
    }

    @Override
    @Transactional
    public void publishDraft(Long id) {
        NewsPage newsPage = newsPageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Draft not found with id: " + id));
        newsPage.setIsDraft(false);
        newsPage.setPublishedAt(LocalDateTime.now());
        newsPageRepository.save(newsPage);
    }

    @Override
    @Transactional
    public void deleteImage(Long id) {
        LOGGER.debug("Attempting to delete image with id {}", id);

        Image image = imageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Image not found with id: " + id));

        NewsPage newsPage = image.getNewsPage();
        if (newsPage != null) {
            newsPage.getImages().remove(image);
        }

        imageRepository.delete(image);
        LOGGER.info("Image with id {} deleted", id);
    }

    @Override
    public BasicEventInfoDto[] getEvents(Long id) {
        LOGGER.info("GET /api/v1/newsPages/events/{}", id);
        NewsPage page = this.newsPageRepository.findByIdWithImagesAndEvents(id)
            .orElseThrow(() -> new NotFoundException("NewsPage not found with id: " + id));

        return page.getEvents().stream()
            .map(event -> {
                BasicEventInfoDto dto = new BasicEventInfoDto(event.getName(), event.getDescription(), event.getId());
                return dto;
            })
            .toArray(BasicEventInfoDto[]::new);
    }

    @Override
    @Transactional
    public DetailedNewsPageDto changeImages(DetailedNewsPageDto newsPageDto) {
        Long newsPageId = newsPageDto.getId();

        NewsPage newsPage = newsPageRepository.findById(newsPageId)
            .orElseThrow(() -> new NotFoundException("NewsPage with ID " + newsPageId + " not found"));

        List<Image> uploadedImages = newsPageDto.getImages().stream()
            .map(img -> {
                img.setNewsPage(newsPage);
                return imageRepository.save(img);
            })
            .toList();

        return mapForSavingInverse(this.newsPageRepository.findNewsPageById(newsPageId));
    }



    private NewsPage mapForSaving(DetailedNewsPageDto newsPageDto) {
        NewsPage message = new NewsPage();
        if (newsPageDto.getId() == 0L) {
            message.setId(null);
        } else {
            message.setId(newsPageDto.getId());
        }
        message.setTitle(newsPageDto.getTitle());
        message.setSummary(newsPageDto.getSummary());
        message.setText(newsPageDto.getText());
        List<Image> images = newsPageDto.getImages();
        for (Image image : images) {
            image.setNewsPage(message);
        }
        message.setImages(images);
        message.setEvents(
            Arrays.stream(newsPageDto.getEventIds())
                .map(id -> eventRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Event not found with id: " + id)))
                .collect(Collectors.toSet())
        );
        message.setPublishedAt(newsPageDto.getPublishedAt());
        message.setIsDraft(newsPageDto.isDraft());
        return message;
    }

    private DetailedNewsPageDto mapForSavingInverse(NewsPage newsPage) {
        DetailedNewsPageDto dto = new DetailedNewsPageDto();

        dto.setId(newsPage.getId());
        dto.setTitle(newsPage.getTitle());
        dto.setSummary(newsPage.getSummary());
        dto.setText(newsPage.getText());
        dto.setImages(
            newsPage.getImages().stream()
                .map(img -> {
                    Image image = new Image();
                    image.setId(img.getId());
                    return image;
                })
                .collect(Collectors.toList())
        );
        dto.setPublishedAt(newsPage.getPublishedAt());
        dto.setDraft(newsPage.getIsDraft());
        if (newsPage.getEvents() != null) {
            dto.setEventIds(
                newsPage.getEvents().stream()
                    .map(Event::getId)
                    .toArray(Long[]::new)
            );
        } else {
            dto.setEventIds(new Long[0]);
        }
        return dto;
    }


    @Override
    public List<NewsPage> findUnread(Long[] readIds) {
        LOGGER.info("Find unread newsPages that dont match ids {}", (Object[]) readIds);
        return newsPageRepository.findAllByOrderByPublishedAtDesc().stream()
            .filter(news -> !Arrays.asList(readIds).contains(news.getId()))
            .toList();
    }

}
