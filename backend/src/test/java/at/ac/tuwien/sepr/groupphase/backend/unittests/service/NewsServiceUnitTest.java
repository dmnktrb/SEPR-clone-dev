package at.ac.tuwien.sepr.groupphase.backend.unittests.service;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SimpleNewsPageService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.NewsPagevalidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NewsServiceUnitTest implements TestData {

    @Mock
    private NewsPageRepository newsPageRepository;

    @Mock
    private NewsPageMapper newsPageMapper;

    @Mock
    private NewsPagevalidator newsPagevalidator;

    @Mock
    private ImageRepository imageRepository;

    @InjectMocks
    private SimpleNewsPageService newsPageService;

    private NewsPage newsPage1;
    private NewsPage newsPage2;
    private List<NewsPage> mockNewsPages;

    @BeforeEach
    void setUpNewsPages() {
        newsPage1 = new NewsPage();
        newsPage1.setId(1L);
        newsPage1.setTitle("First");
        newsPage1.setPublishedAt(LocalDateTime.now().minusDays(2));
        Image image1 = new Image();
        image1.setId(1L);
        newsPage1.setImages(List.of(image1));

        newsPage2 = new NewsPage();
        newsPage2.setId(2L);
        newsPage2.setTitle("Second");
        newsPage2.setPublishedAt(LocalDateTime.now());
        Image image2 = new Image();
        image1.setId(2L);
        newsPage1.setImages(List.of(image1, image2));

        mockNewsPages = List.of(newsPage2, newsPage1);
    }

    @Test
    public void givenNothing_whenFindAllPages_thenReturnEmptyList() {
        when(newsPageRepository.findAllByOrderByPublishedAtDesc()).thenReturn(List.of());

        List<NewsPage> pages = newsPageService.findAll();

        assertAll(
            () -> assertNotNull(pages),
            () -> assertEquals(0, pages.size())
        );
        verify(newsPageRepository).findAllByOrderByPublishedAtDesc();
    }

    @Test
    public void givenTwoEntries_WhenFindAllPages_thenReturnTwoEntries() {
        when(newsPageRepository.findAllByOrderByPublishedAtDesc()).thenReturn(mockNewsPages);

        List<NewsPage> pages = newsPageService.findAll();

        assertAll(
            () -> assertNotNull(pages),
            () -> assertEquals(2, pages.size()),
            () -> assertEquals(newsPage2, pages.get(0)),
            () -> assertEquals(newsPage1, pages.get(1))
        );
    }

    @Test
    public void givenTwoEntries_WhenFindAllWithImages_thenReturnTwoEntries() {
        when(newsPageRepository.findAllWithImages()).thenReturn(mockNewsPages);

        List<NewsPage> pages = newsPageService.findAllWithImages();

        assertAll(
            () -> assertNotNull(pages),
            () -> assertEquals(2, pages.size()),
            () -> assertEquals(newsPage2, pages.get(0)),
            () -> assertEquals(newsPage1, pages.get(1)));
    }

    @Test
    public void givenId_WhenFindOnePage_thenReturnOnePage() {
        when(newsPageRepository.findById(2L)).thenReturn(Optional.of(newsPage2));

        Optional<NewsPage> pageOptional = newsPageRepository.findById(2L);

        assertAll(
            () -> assertTrue(pageOptional.isPresent()),
            () -> assertEquals(newsPage2, pageOptional.get())
        );
    }

    @Test
    public void givenId_henFindOnePageWithImagesAndEvents_thenReturnOnePage() {
        when(newsPageRepository.findByIdWithImagesAndEvents(2L)).thenReturn(Optional.of(newsPage2));

        Optional<NewsPage> pageOptional = newsPageRepository.findByIdWithImagesAndEvents(2L);

        assertAll(
            () -> assertTrue(pageOptional.isPresent()),
            () -> assertEquals(newsPage2, pageOptional.get())
        );
    }

    @Test
    public void givenValidDraftDto_whenPublishNewsPage_thenDtoIsSavedAndReturned() throws ValidationException {
        DetailedNewsPageDto inputDto = new DetailedNewsPageDto();
        inputDto.setId(1L);
        inputDto.setTitle("Test Title");
        inputDto.setSummary("Test Summary");
        inputDto.setText("Test Text");
        inputDto.setDraft(true);
        inputDto.setEventIds(new Long[]{});
        inputDto.setImages(List.of());

        NewsPage mappedEntity = new NewsPage();
        mappedEntity.setId(1L);
        mappedEntity.setTitle("Test Title");
        mappedEntity.setSummary("Test Summary");
        mappedEntity.setText("Test Text");
        mappedEntity.setIsDraft(true);

        NewsPage savedEntity = new NewsPage();
        savedEntity.setId(1L);
        savedEntity.setTitle("Test Title");
        savedEntity.setSummary("Test Summary");
        savedEntity.setText("Test Text");
        savedEntity.setPublishedAt(LocalDateTime.MAX.minusYears(1));
        savedEntity.setIsDraft(true);

        DetailedNewsPageDto returnedDto = new DetailedNewsPageDto();
        returnedDto.setId(1L);
        returnedDto.setTitle("Test Title");
        returnedDto.setSummary("Test Summary");
        returnedDto.setText("Test Text");
        returnedDto.setDraft(true);
        returnedDto.setPublishedAt(LocalDateTime.MAX.minusYears(1));

        doNothing().when(newsPagevalidator).validateForCreation(inputDto);
        when(newsPageMapper.mapForSaving(eq(inputDto), any())).thenReturn(mappedEntity);
        when(newsPageRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(newsPageMapper.mapForReturnAfterSaving(savedEntity)).thenReturn(returnedDto);

        DetailedNewsPageDto result = newsPageService.publishNewsPage(inputDto);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals("Test Title", result.getTitle()),
            () -> assertEquals(LocalDateTime.MAX.minusYears(1), result.getPublishedAt()),
            () -> verify(newsPagevalidator).validateForCreation(inputDto),
            () -> verify(newsPageRepository).save(mappedEntity),
            () -> verify(newsPageMapper).mapForReturnAfterSaving(savedEntity)
        );
    }

    @Test
    public void givenValidId_whenFindOneImageLinkedToNewsPage_thenReturnImage() throws ValidationException {
        Long imageId = 42L;
        Image image = new Image();
        image.setId(imageId);

        doNothing().when(newsPagevalidator).validateId(imageId);
        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        Image result = newsPageService.findOneImageLinkedToNewsPageByItsId(imageId);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(imageId, result.getId()),
            () -> verify(newsPagevalidator).validateId(imageId),
            () -> verify(imageRepository).findById(imageId)
        );
    }

    @Test
    public void givenValidUpdateRequest_whenSaveChanges_thenReturnUpdatedDto() throws ValidationException {
        Long newsPageId = 1L;
        Long retainedImageId = 101L;

        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(newsPageId);
        dto.setTitle("Updated Title");
        dto.setSummary("Updated Summary");
        dto.setText("Updated Text");
        dto.setDraft(false);
        dto.setPublishedAt(null);
        dto.setEventIds(new Long[0]);

        Image retainedImage = new Image();
        retainedImage.setId(retainedImageId);
        Image deletedImage = new Image();
        deletedImage.setId(102L);

        Image newImage = new Image();
        newImage.setId(1L);
        dto.setImages(List.of(newImage));

        NewsPage existingNewsPage = new NewsPage();
        existingNewsPage.setId(newsPageId);
        existingNewsPage.setImages(List.of(retainedImage, deletedImage));

        when(newsPageRepository.findByIdWithImages(newsPageId)).thenReturn(Optional.of(existingNewsPage));
        doNothing().when(newsPagevalidator).validateForUpdate(dto);
        when(newsPageRepository.save(any(NewsPage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(newsPageMapper.mapForSaving(any(), any())).thenCallRealMethod();
        when(newsPageMapper.mapForReturnAfterSaving(any())).thenCallRealMethod();

        DetailedNewsPageDto result = newsPageService.saveChanges(dto, List.of(retainedImageId));

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(newsPageId, result.getId()),
            () -> assertEquals("Updated Title", result.getTitle()),
            () -> assertTrue(result.getPublishedAt() != null),
            () -> verify(imageRepository).deleteAll(List.of(deletedImage)),
            () -> verify(newsPageRepository).flush(),
            () -> verify(newsPageRepository).save(any(NewsPage.class))
        );
    }

    @Test
    public void givenValidId_whenDelete_thenNewsPageIsDeleted() throws ValidationException {
        Long id = 1L;
        NewsPage newsPage = new NewsPage();
        newsPage.setId(id);

        doNothing().when(newsPagevalidator).validateId(id);
        when(newsPageRepository.findById(id)).thenReturn(Optional.of(newsPage));
        doNothing().when(newsPageRepository).delete(newsPage);

        newsPageService.delete(id);

        verify(newsPagevalidator).validateId(id);
        verify(newsPageRepository).findById(id);
        verify(newsPageRepository).delete(newsPage);
    }

    @Test
    public void givenNonExistingId_whenDelete_thenThrowNotFoundException() throws ValidationException {
        Long id = 999L;
        doNothing().when(newsPagevalidator).validateId(id);
        when(newsPageRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> newsPageService.delete(id));
        verify(newsPagevalidator).validateId(id);
        verify(newsPageRepository).findById(id);
    }


    @Test
    public void givenValidDraftId_whenPublishDraft_thenDraftIsPublished() throws ValidationException {
        Long id = 1L;
        NewsPage draft = new NewsPage();
        draft.setId(id);
        draft.setIsDraft(true);
        draft.setPublishedAt(null);

        doNothing().when(newsPagevalidator).validateId(id);
        when(newsPageRepository.findById(id)).thenReturn(Optional.of(draft));
        when(newsPageRepository.save(any(NewsPage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        newsPageService.publishDraft(id);

        assertAll(
            () -> assertFalse(draft.getIsDraft()),
            () -> assertNotNull(draft.getPublishedAt())
        );
        verify(newsPagevalidator).validateId(id);
        verify(newsPageRepository).findById(id);
        verify(newsPageRepository).save(draft);
    }

    @Test
    public void givenInvalidId_whenPublishDraft_thenThrowNotFoundException() throws ValidationException {
        Long invalidId = 404L;
        doNothing().when(newsPagevalidator).validateId(invalidId);
        when(newsPageRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> newsPageService.publishDraft(invalidId));

        verify(newsPagevalidator).validateId(invalidId);
        verify(newsPageRepository).findById(invalidId);
    }

    @Test
    public void givenValidImageId_whenDeleteImage_thenImageIsDeletedAndDetachedFromNewsPage() throws ValidationException {
        Long imageId = 10L;
        Image image = new Image();
        image.setId(imageId);
        NewsPage newsPage = new NewsPage();
        image.setNewsPage(newsPage);
        newsPage.setImages(new ArrayList<>(List.of(image)));

        doNothing().when(newsPagevalidator).validateId(imageId);
        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));
        newsPageService.deleteImage(imageId);

        assertFalse(newsPage.getImages().contains(image));
        verify(newsPagevalidator).validateId(imageId);
        verify(imageRepository).findById(imageId);
        verify(imageRepository).delete(image);
    }

    @Test
    public void givenNonExistentImageId_whenDeleteImage_thenThrowNotFoundException() throws ValidationException {
        Long imageId = 404L;
        doNothing().when(newsPagevalidator).validateId(imageId);
        when(imageRepository.findById(imageId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> newsPageService.deleteImage(imageId));
        verify(newsPagevalidator).validateId(imageId);
        verify(imageRepository).findById(imageId);
        verify(imageRepository, never()).delete(any());
    }

    @Test
    public void givenValidId_whenGetEvents_thenReturnEventDtos() throws ValidationException {
        Long newsPageId = 1L;
        Event event = new Event();
        event.setId(101L);
        event.setName("Event Title");
        event.setDescription("Event Description");

        NewsPage newsPage = new NewsPage();
        newsPage.setId(newsPageId);
        newsPage.setEvents(Set.of(event));

        doNothing().when(newsPagevalidator).validateId(newsPageId);
        when(newsPageRepository.findByIdWithImagesAndEvents(newsPageId)).thenReturn(Optional.of(newsPage));

        BasicEventInfoDto[] result = newsPageService.getEvents(newsPageId);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(1, result.length),
            () -> assertEquals(event.getName(), result[0].title()),
            () -> assertEquals(event.getDescription(), result[0].summary()),
            () -> assertEquals(event.getId(), result[0].id())
        );
    }

    @Test
    public void givenDto_whenChangeImages_thenImagesAreReplacedAndDtoReturned() throws ValidationException {
        Long newsPageId = 2L;
        Image image = new Image();
        image.setId(200L);

        DetailedNewsPageDto dto = new DetailedNewsPageDto();
        dto.setId(newsPageId);
        dto.setImages(List.of(image));

        NewsPage newsPage = new NewsPage();
        newsPage.setId(newsPageId);

        doNothing().when(newsPagevalidator).validateId(newsPageId);
        when(newsPageRepository.findById(newsPageId)).thenReturn(Optional.of(newsPage));
        when(imageRepository.save(any(Image.class))).thenReturn(image);
        when(newsPageRepository.findNewsPageById(newsPageId)).thenReturn(newsPage);
        when(newsPageMapper.mapForReturnAfterSaving(newsPage)).thenCallRealMethod();

        DetailedNewsPageDto result = newsPageService.changeImages(dto);

        assertNotNull(result);
        verify(imageRepository, times(1)).save(image);
    }

    @Test
    public void givenReadIds_whenFindUnread_thenReturnUnreadNewsPages() {
        Long[] readIds = new Long[]{1L, 2L};
        NewsPage np1 = new NewsPage();
        np1.setId(3L);
        List<NewsPage> unreadPages = List.of(np1);

        when(newsPageRepository.findUnreadWithImagesAndEvents(List.of(readIds))).thenReturn(unreadPages);

        List<NewsPage> result = newsPageService.findUnread(readIds);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(1, result.size()),
            () -> assertEquals(np1, result.get(0))
        );
    }






}
