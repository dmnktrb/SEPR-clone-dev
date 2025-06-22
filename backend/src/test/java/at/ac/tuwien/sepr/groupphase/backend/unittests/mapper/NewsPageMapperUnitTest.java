package at.ac.tuwien.sepr.groupphase.backend.unittests.mapper;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class NewsPageMapperUnitTest implements TestData{

    private final NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
        .withId(ID)
        .withTitle(TEST_NEWS_TITLE)
        .withSummary(TEST_NEWS_SUMMARY)
        .withText(TEST_NEWS_TEXT)
        .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
        .withIsDraft(IS_DRAFT)
        .build();

    private final DetailedNewsPageDto detailedNewsPageDto = new DetailedNewsPageDto();

    @BeforeEach
    void setUpDto() {
        detailedNewsPageDto.setId(ID);
        detailedNewsPageDto.setTitle(TEST_NEWS_TITLE);
        detailedNewsPageDto.setSummary(TEST_NEWS_SUMMARY);
        detailedNewsPageDto.setText(TEST_NEWS_TEXT);
        detailedNewsPageDto.setDraft(IS_DRAFT);
        detailedNewsPageDto.setPublishedAt(TEST_NEWS_PUBLISHED_AT);
    }

    private final SimpleNewsPageDto simpleNewsPageDto = new SimpleNewsPageDto();

    @BeforeEach
    void setUpSimpleDto() {
        simpleNewsPageDto.setId(ID);
        simpleNewsPageDto.setTitle(TEST_NEWS_TITLE);
        simpleNewsPageDto.setSummary(TEST_NEWS_SUMMARY);
        simpleNewsPageDto.setDraft(IS_DRAFT);
        simpleNewsPageDto.setPublishedAt(TEST_NEWS_PUBLISHED_AT);
    }

    private final NewsPageInquiryDto inquiryDto = new NewsPageInquiryDto();
    private final EventRepository eventRepository = mock(EventRepository.class);

    @BeforeEach
    void setUpInquiryDto() {
        inquiryDto.setTitle(TEST_NEWS_TITLE);
        inquiryDto.setSummary(TEST_NEWS_SUMMARY);
        inquiryDto.setText(TEST_NEWS_TEXT);
    }

    @Autowired
    private NewsPageMapper newsPageMapper;

    @Test
    public void givenNothing_WhenMapEntityToSimpleNewsPageDto_ThenSimpleNewsPageDtoHasAllProperties() {
        SimpleNewsPageDto simpleNewsPageDto = newsPageMapper.newsPageToSimpleNewsPageDto(newsPage);
        assertAll(
            () -> assertEquals(ID, simpleNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, simpleNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, simpleNewsPageDto.getSummary()),
            () -> assertEquals(IS_DRAFT, simpleNewsPageDto.isDraft()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleNewsPageDto.getPublishedAt())
        );
    }

    @Test
    public void givenNothing_WhenMapListOfNewsPageToListOfSimpleNewsPageDto_ThenListOfSimpleNewsPageDtoHasExpectedLength() {
        List<SimpleNewsPageDto> simpleNewsPageDtoList = this.newsPageMapper.newsPageToSimpleNewsPageDto(List.of(newsPage, newsPage, newsPage));

        assertAll(
            () -> assertEquals(3,(simpleNewsPageDtoList.size()))
        );
    }

    @Test
    public void givenNothing_WhenMapEntityToDetailedNewsPageDto_ThenDetailedNewsPageDtoHasAllProperties() {
        DetailedNewsPageDto detailedNewsPageDto = newsPageMapper.newsPageToDetailedNewsPageDto(newsPage);

        assertAll(
            () -> assertEquals(ID, detailedNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, detailedNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, detailedNewsPageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, detailedNewsPageDto.getText()),
            () -> assertEquals(IS_DRAFT, detailedNewsPageDto.isDraft()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, detailedNewsPageDto.getPublishedAt())
        );
    }

    @Test
    public void givenNothing_whenMapDetailedMessageDtoToEntity_thenEntityHasAllProperties() {
        NewsPage newsPage = newsPageMapper.detailedNewsPageDtoToNewsPage(detailedNewsPageDto);

        assertAll(
            () -> assertEquals(ID, newsPage.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, newsPage.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, newsPage.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, newsPage.getText()),
            () -> assertEquals(IS_DRAFT, newsPage.getIsDraft()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, newsPage.getPublishedAt())
        );
    }

    @Test
    public void givenNothing_WhenMapNewsPageInquiryDtoToEntity_ThenEntityHasAllProperties() {
        NewsPage newsPage = newsPageMapper.newsPageInquiryDtoToNewsPage(inquiryDto);

        assertAll(
            () -> assertEquals(TEST_NEWS_TITLE, newsPage.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, newsPage.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, newsPage.getText())
        );
    }

    @Test
    public void givenNothing_WhenMapEntityToNewsPageInquiryDtoThenInquiryDtoHasAllProperties() {
        NewsPageInquiryDto inquiryDto = newsPageMapper.newsPageToNewsPageInquiryDto(newsPage);

        assertAll(
            () -> assertEquals(TEST_NEWS_TITLE, inquiryDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, inquiryDto.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, inquiryDto.getText())
        );
    }

    @Test
    public void givenValidDto_whenMapForSaving_thenCorrectEntityCreated() {
        Image image = new Image();
        image.setId(5L);
        Event mockEvent = new Event();
        mockEvent.setId(100L);
        when(eventRepository.findById(100L)).thenReturn(Optional.of(mockEvent));
        detailedNewsPageDto.setImages(List.of(image));
        detailedNewsPageDto.setEventIds(new Long[] { 100L });
        NewsPage result = newsPageMapper.mapForSaving(detailedNewsPageDto, eventRepository);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(detailedNewsPageDto.getId(), result.getId()),
            () -> assertEquals(detailedNewsPageDto.getTitle(), result.getTitle()),
            () -> assertEquals(detailedNewsPageDto.getSummary(), result.getSummary()),
            () -> assertEquals(detailedNewsPageDto.getText(), result.getText()),
            () -> assertEquals(detailedNewsPageDto.getIsDraft(), result.getIsDraft()),
            () -> assertEquals(detailedNewsPageDto.getPublishedAt(), result.getPublishedAt()),
            () -> assertEquals(1, result.getImages().size()),
            () -> assertSame(result, result.getImages().get(0).getNewsPage()),
            () -> assertEquals(1, result.getEvents().size())
        );

    }

    @Test
    public void givenValidNewsPage_whenMapForReturnAfterSaving_thenCorrectDtoCreated() {
        Long imageId = 10L;
        Long eventId = 100L;
        Image image = new Image();
        image.setId(imageId);
        Event event = new Event();
        event.setId(eventId);
        newsPage.setImages(List.of(image));
        newsPage.setEvents(Set.of(event));
        image.setNewsPage(newsPage);
        DetailedNewsPageDto result = newsPageMapper.mapForReturnAfterSaving(newsPage);
        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(ID, result.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, result.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, result.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, result.getText()),
            () -> assertEquals(IS_DRAFT, result.isDraft()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, result.getPublishedAt()),
            () -> assertEquals(1, result.getImages().size()),
            () -> assertEquals(imageId, result.getImages().get(0).getId()),
            () -> assertEquals(1, result.getEventIds().length),
            () -> assertEquals(eventId, result.getEventIds()[0])
        );
    }

    @Test
    public void givenValidInput_whenMapToDetailedNewsPageDto_thenDtoIsCorrectlyMapped() throws IOException, JsonProcessingException {
        MockMultipartFile mockFile = new MockMultipartFile("image", "test.jpg", "image/jpeg", "dummy".getBytes());
        MultipartFile[] images = new MultipartFile[]{mockFile};
        List<String> filetypes = List.of("image/jpeg");

        Long[] eventIds = new Long[]{42L, 99L};
        ObjectMapper mapper = new ObjectMapper();
        String eventIdsJson = mapper.writeValueAsString(eventIds);

        DetailedNewsPageDto detailedNewsPageDto_1 = newsPageMapper.mapToDetailedNewsPageDto(
            50L, TEST_NEWS_TITLE, TEST_NEWS_SUMMARY, TEST_NEWS_TEXT, IS_DRAFT, images, filetypes, eventIdsJson
        );

        assertAll(
            () -> assertEquals(50L, detailedNewsPageDto_1.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, detailedNewsPageDto_1.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, detailedNewsPageDto_1.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, detailedNewsPageDto_1.getText()),
            () -> assertEquals(IS_DRAFT, detailedNewsPageDto_1.isDraft()),
            () -> assertNull(detailedNewsPageDto_1.getPublishedAt()),
            () -> assertEquals(1, detailedNewsPageDto_1.getImages().size()),
            () -> assertEquals("image/jpeg", detailedNewsPageDto_1.getImages().get(0).getFiletype()),
            () -> assertArrayEquals(eventIds, detailedNewsPageDto_1.getEventIds())
        );
    }

    @Test
    public void givenDetailedNewsPageDto_whenMapToResponseDto_thenCorrectNewsPageCreationResponseDto() {
        Image image = new Image();
        image.setId(5L);

        detailedNewsPageDto.setImages(List.of(image));
        detailedNewsPageDto.setEventIds(new Long[]{101L, 102L});

        NewsPageCreationResponseDto result = newsPageMapper.mapToResponseDto(detailedNewsPageDto);

        assertAll(
            () -> assertEquals(detailedNewsPageDto.getId(), result.getId()),
            () -> assertEquals(detailedNewsPageDto.getTitle(), result.getTitle()),
            () -> assertEquals(detailedNewsPageDto.getSummary(), result.getSummary()),
            () -> assertEquals(detailedNewsPageDto.getText(), result.getText()),
            () -> assertEquals(detailedNewsPageDto.getIsDraft(), result.isDraft()),
            () -> assertEquals(detailedNewsPageDto.getPublishedAt(), result.getPublishedAt()),
            () -> assertArrayEquals(new Long[]{5L}, result.getImageIds()),
            () -> assertArrayEquals(new Long[]{101L, 102L}, result.getEventIds())
        );
    }

    @Test
    public void givenSimpleNewsPageDto_whenMapToResponseDto_thenCorrectResponseDtoCreated() {
        Image image = new Image();
        image.setId(42L);
        simpleNewsPageDto.setImages(List.of(image));
        simpleNewsPageDto.setEventIds(new Long[]{201L, 202L});

        NewsPageCreationResponseDto result = newsPageMapper.mapToResponseDto(simpleNewsPageDto);

        assertAll(
            () -> assertNotNull(result),
            () -> assertEquals(simpleNewsPageDto.getId(), result.getId()),
            () -> assertEquals(simpleNewsPageDto.getTitle(), result.getTitle()),
            () -> assertEquals(simpleNewsPageDto.getSummary(), result.getSummary()),
            () -> assertEquals(simpleNewsPageDto.isDraft(), result.isDraft()),
            () -> assertEquals(simpleNewsPageDto.getPublishedAt(), result.getPublishedAt()),
            () -> assertArrayEquals(new Long[]{42L}, result.getImageIds()),
            () -> assertArrayEquals(new Long[]{201L, 202L}, result.getEventIds())
        );
    }


}
