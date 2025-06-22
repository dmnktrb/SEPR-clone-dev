package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class NewsPageMappingTest implements TestData {

    private final NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
        .withId(ID)
        .withTitle(TEST_NEWS_TITLE)
        .withSummary(TEST_NEWS_SUMMARY)
        .withText(TEST_NEWS_TEXT)
        .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
        .build();
    @Autowired
    private NewsPageMapper newsPageMapper;

    @Test
    public void givenNothing_whenMapDetailedMessageDtoToEntity_thenEntityHasAllProperties() {
        DetailedNewsPageDto detailedNewsPageDto = newsPageMapper.newsPageToDetailedNewsPageDto(newsPage);
        assertAll(
            () -> assertEquals(ID, detailedNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, detailedNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, detailedNewsPageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_TEXT, detailedNewsPageDto.getText()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, detailedNewsPageDto.getPublishedAt())
        );
    }

    @Test
    public void givenNothing_whenMapListWithTwoMessageEntitiesToSimpleDto_thenGetListWithSizeTwoAndAllProperties() {
        List<NewsPage> newsPages = new ArrayList<>();
        newsPages.add(newsPage);
        newsPages.add(newsPage);

        List<SimpleNewsPageDto> simpleNewsPageDtos = newsPageMapper.newsPageToSimpleNewsPageDto(newsPages);
        assertEquals(2, simpleNewsPageDtos.size());
        SimpleNewsPageDto simpleNewsPageDto = simpleNewsPageDtos.get(0);
        assertAll(
            () -> assertEquals(ID, simpleNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, simpleNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, simpleNewsPageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleNewsPageDto.getPublishedAt())
        );
    }


}
