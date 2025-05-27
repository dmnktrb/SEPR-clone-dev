package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NewsPageService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.NewsPagevalidator;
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

@Service
public class SimpleNewsPageService implements NewsPageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NewsPageRepository newsPageRepository;
    private final EventRepository eventRepository;
    private final ImageRepository imageRepository;
    private final NewsPagevalidator newsPagevalidator;
    private final NewsPageMapper newsPageMapper;

    public SimpleNewsPageService(NewsPageRepository newsPageRepository, EventRepository eventRepository, ImageRepository imageRepository, NewsPagevalidator newsPagevalidator, NewsPageMapper newsPageMapper) {
        this.newsPageRepository = newsPageRepository;
        this.eventRepository = eventRepository;
        this.imageRepository = imageRepository;
        this.newsPagevalidator = newsPagevalidator;
        this.newsPageMapper = newsPageMapper;
    }

    @Override
    public List<NewsPage> findAll() {
        LOGGER.debug("Find all newspages");
        return newsPageRepository.findAllByOrderByPublishedAtDesc();
    }

    @Override
    public List<NewsPage> findAllWithImages() {
        LOGGER.debug("Find all newspages");
        return newsPageRepository.findAllWithImages();
    }

    @Override
    public NewsPage findOne(Long id) throws ValidationException {
        LOGGER.debug("Find newspage with id {}", id);
        this.newsPagevalidator.validateId(id);
        Optional<NewsPage> newspage = newsPageRepository.findById(id);
        if (newspage.isPresent()) {
            return newspage.get();
        } else {
            throw new NotFoundException(String.format("Could not find newspage with id %s", id));
        }
    }

    @Override
    public NewsPage findOneWithImages(Long id) throws ValidationException {
        LOGGER.info("Find newspage with id {}", id);
        this.newsPagevalidator.validateId(id);
        return newsPageRepository.findByIdWithImagesAndEvents(id)
            .orElseThrow(() -> new NotFoundException("Could not find newspage with id " + id));
    }

    @Override
    @Transactional
    public DetailedNewsPageDto publishNewsPage(DetailedNewsPageDto newsPage) throws ValidationException {
        LOGGER.debug("Publish new newsPage {}", newsPage);
        this.newsPagevalidator.validateForCreation(newsPage);
        if (newsPage.isDraft()) {
            newsPage.setPublishedAt(LocalDateTime.MAX.minusYears(1));
        } else {
            newsPage.setPublishedAt(LocalDateTime.now());
        }
        NewsPage saved = newsPageRepository.save(this.newsPageMapper.mapForSaving(newsPage, eventRepository));
        LOGGER.info("NewsPage saved with id {} and title '{}'", saved.getId(), saved.getTitle());
        return this.newsPageMapper.mapForReturnAfterSaving(saved);
    }

    @Override
    public Image findOneImageLinkedToNewsPageByItsId(Long id) throws ValidationException {
        LOGGER.debug("Find newspage with id {}", id);
        this.newsPagevalidator.validateId(id);
        return imageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Image not found with id: " + id));
    }

    @Override
    @Transactional
    public DetailedNewsPageDto saveChanges(DetailedNewsPageDto newsPageDto, List<Long> retainedImageIds) throws ValidationException {
        LOGGER.debug("Starting update process for NewsPage with ID: {}", newsPageDto.getId());

        LOGGER.debug("Validating NewsPage DTO for update");
        this.newsPagevalidator.validateForUpdate(newsPageDto);

        LOGGER.info("Fetching existing NewsPage entity from database with ID: {}", newsPageDto.getId());
        NewsPage existing = newsPageRepository.findByIdWithImages(newsPageDto.getId())
            .orElseThrow(() -> new NotFoundException("NewsPage not found with id: " + newsPageDto.getId()));

        LOGGER.info("Identifying images to delete (not in retainedImageIds) for NewsPage ID: {}", newsPageDto.getId());
        List<Image> toDelete = existing.getImages().stream()
            .filter(image -> !retainedImageIds.contains(image.getId()))
            .toList();

        LOGGER.debug("Deleting of old images from database");
        imageRepository.deleteAll(toDelete);

        LOGGER.info("Collecting retained images (not deleted) for NewsPage ID: {}", newsPageDto.getId());
        List<Image> retained = existing.getImages().stream()
            .filter(image -> retainedImageIds.contains(image.getId()))
            .toList();

        LOGGER.info("Number of retained images: {}", retained.size());

        LOGGER.info("Adding newly uploaded images from request");
        List<Image> uploaded = newsPageDto.getImages();
        LOGGER.info("Number of new uploaded images: {}", uploaded.size());

        List<Image> allImages = new ArrayList<>();
        allImages.addAll(retained);
        allImages.addAll(uploaded);

        if (newsPageDto.getPublishedAt() == null) {
            LOGGER.info("PublishedAt was null, setting current timestamp");
            newsPageDto.setPublishedAt(LocalDateTime.now());
        }

        LOGGER.debug("Setting final list of {} images on NewsPage DTO", allImages.size());
        newsPageDto.setImages(allImages);

        LOGGER.info("Saving updated NewsPage entity to database");
        NewsPage updated = newsPageRepository.save(this.newsPageMapper.mapForSaving(newsPageDto, eventRepository));

        LOGGER.debug("Flushing persistence context to ensure all changes are written to the database");
        newsPageRepository.flush();

        LOGGER.info("Update completed successfully for NewsPage ID: {}", updated.getId());
        return this.newsPageMapper.mapForReturnAfterSaving(updated);
    }


    @Override
    @Transactional
    public void delete(Long id) throws ValidationException {
        LOGGER.debug("Deleting NewsPage with id {}", id);
        this.newsPagevalidator.validateId(id);
        NewsPage newsPage = newsPageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("NewsPage not found with id: " + id));
        newsPageRepository.delete(newsPage);
    }

    @Override
    @Transactional
    public void publishDraft(Long id) throws ValidationException {
        LOGGER.debug("Publishing draft with id {}", id);
        this.newsPagevalidator.validateId(id);
        NewsPage newsPage = newsPageRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Draft not found with id: " + id));
        newsPage.setIsDraft(false);
        newsPage.setPublishedAt(LocalDateTime.now());
        newsPageRepository.save(newsPage);
    }

    @Override
    @Transactional
    public void deleteImage(Long id) throws ValidationException {
        LOGGER.debug("Attempting to delete image with id {}", id);
        this.newsPagevalidator.validateId(id);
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
    public BasicEventInfoDto[] getEvents(Long id) throws ValidationException {
        LOGGER.info("GET /api/v1/newsPages/events/{}", id);
        this.newsPagevalidator.validateId(id);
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
    public DetailedNewsPageDto changeImages(DetailedNewsPageDto newsPageDto) throws ValidationException {
        LOGGER.info("Changing images for {}", newsPageDto.getId());
        this.newsPagevalidator.validateId(newsPageDto.getId());
        this.newsPagevalidator.validateImageType(newsPageDto.getImages());

        NewsPage newsPage = newsPageRepository.findById(newsPageDto.getId())
            .orElseThrow(() -> new NotFoundException("NewsPage with ID " + newsPageDto.getId() + " not found"));
        newsPageDto.getImages().stream()
            .map(img -> {
                img.setNewsPage(newsPage);
                return imageRepository.save(img);
            })
            .toList();

        return this.newsPageMapper.mapForReturnAfterSaving(this.newsPageRepository.findNewsPageById(newsPageDto.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NewsPage> findUnread(Long[] readIds) {
        LOGGER.info("Find unread newsPages that dont match ids {}", (Object[]) readIds);
        return newsPageRepository.findUnreadWithImagesAndEvents(Arrays.asList(readIds));
    }

    @Override
    public List<NewsPageCreationResponseDto> findAllNotDraft() {
        LOGGER.info("Find all non-draft newsPages");
        List<NewsPage> list = newsPageRepository.findByIsDraftIsFalseWithRelations();

        List<NewsPageCreationResponseDto> responseDtos = new ArrayList<>();

        for (NewsPage newsPage : list) {
            Long[] imageIds = newsPage.getImages() != null
                ? newsPage.getImages().stream().map(Image::getId).toArray(Long[]::new)
                : new Long[0];

            Long[] eventIds = newsPage.getEvents() != null
                ? newsPage.getEvents().stream().map(Event::getId).toArray(Long[]::new)
                : new Long[0];

            NewsPageCreationResponseDto dto = new NewsPageCreationResponseDto.Builder()
                .withId(newsPage.getId())
                .withTitle(newsPage.getTitle())
                .withSummary(newsPage.getSummary())
                .withText(newsPage.getText())
                .withDraft(newsPage.getIsDraft())
                .withImageIds(imageIds)
                .withEventIds(eventIds)
                .withPublishedAt(newsPage.getPublishedAt())
                .build();

            responseDtos.add(dto);
        }
        return responseDtos;
    }
}
