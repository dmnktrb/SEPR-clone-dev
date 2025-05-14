package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class NewsPageEndpointTest implements TestData {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NewsPageMapper newsPageMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    private NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
        .withTitle(TEST_NEWS_TITLE)
        .withSummary(TEST_NEWS_SUMMARY)
        .withText(TEST_NEWS_TEXT)
        .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
        .build();

    @BeforeEach
    public void beforeEach() {
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        newsPage = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE)
            .withSummary(TEST_NEWS_SUMMARY)
            .withText(TEST_NEWS_TEXT)
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .build();
    }

    @Test
    public void givenNothing_whenFindAll_thenEmptyList() throws Exception {
        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        List<SimpleNewsPageDto> simpleNewsPageDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
            SimpleNewsPageDto[].class));

        assertEquals(0, simpleNewsPageDtos.size());
    }

    @Test
    public void givenOneNewsPage_whenFindAll_thenListWithSizeOneAndNewsPageWithAllPropertiesExceptSummary()
        throws Exception {
        newsPageRepository.save(newsPage);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        List<SimpleNewsPageDto> simpleNewsPageDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
            SimpleNewsPageDto[].class));

        assertEquals(1, simpleNewsPageDtos.size());
        SimpleNewsPageDto simpleNewsPageDto = simpleNewsPageDtos.get(0);
        assertAll(
            () -> assertEquals(newsPage.getId(), simpleNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, simpleNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, simpleNewsPageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleNewsPageDto.getPublishedAt())
        );
    }

    @Test
    public void givenOneNewsPage_whenFindById_thenNewsPageWithAllProperties() throws Exception {
        newsPageRepository.save(newsPage);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", newsPage.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType())
        );

        DetailedNewsPageDto detailedNewsPageDto = objectMapper.readValue(response.getContentAsString(),
            DetailedNewsPageDto.class);

        assertEquals(newsPage, newsPageMapper.detailedNewsPageDtoToNewsPage(detailedNewsPageDto));
    }

    @Test
    public void givenOneNewsPage_whenFindByNonExistingId_then404() throws Exception {
        newsPageRepository.save(newsPage);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", -1)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
    }

    @Test
    public void givenNothing_whenPost_thenNewsPageWithAllSetPropertiesPlusIdAndPublishedDate() throws Exception {
        newsPage.setPublishedAt(null);
        NewsPageInquiryDto newsPageInquiryDto = newsPageMapper.newsPageToNewsPageInquiryDto(newsPage);
        String body = objectMapper.writeValueAsString(newsPageInquiryDto);

        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.CREATED.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        DetailedNewsPageDto newsPageResponse = objectMapper.readValue(response.getContentAsString(),
            DetailedNewsPageDto.class);

        assertNotNull(newsPageResponse.getId());
        assertNotNull(newsPageResponse.getPublishedAt());
        assertTrue(isNow(newsPageResponse.getPublishedAt()));
        //Set generated properties to null to make the response comparable with the original input
        newsPageResponse.setId(null);
        newsPageResponse.setPublishedAt(null);
        assertEquals(newsPage, newsPageMapper.detailedNewsPageDtoToNewsPage(newsPageResponse));
    }

    @Test
    public void givenNothing_whenPostInvalid_then400() throws Exception {
        newsPage.setTitle(null);
        newsPage.setSummary(null);
        newsPage.setText(null);
        NewsPageInquiryDto newsPageInquiryDto = newsPageMapper.newsPageToNewsPageInquiryDto(newsPage);
        String body = objectMapper.writeValueAsString(newsPageInquiryDto);

        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus()),
            () -> {
                //Reads the errors from the body
                String content = response.getContentAsString();
                content = content.substring(content.indexOf('[') + 1, content.indexOf(']'));
                String[] errors = content.split(",");
                assertEquals(3, errors.length);
            }
        );
    }

    @Test
    public void givenThreeNewsPage_whenGetUnreadWithNonExistingId_thenReturnEverything() throws Exception {
        NewsPage news2 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE + " 2")
            .withSummary(TEST_NEWS_SUMMARY + " 2")
            .withText(TEST_NEWS_TEXT + " 2")
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .build();

        newsPageRepository.save(news2);

        NewsPage news3 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE + " 3")
            .withSummary(TEST_NEWS_SUMMARY + " 3")
            .withText(TEST_NEWS_TEXT + " 3")
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .build();

        newsPageRepository.save(news3);

        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI + "/unread")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[-10]")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();


        assertAll(
            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType()),

            () -> assertTrue(response.getContentAsString().contains("\"id\":" + news2.getId())),
            () -> assertTrue(response.getContentAsString().contains("\"title\":\"" + news2.getTitle() + "\"")),
            () -> assertTrue(response.getContentAsString().contains("\"summary\":\"" + news2.getSummary() + "\"")),

            () -> assertTrue(response.getContentAsString().contains("\"id\":" + news3.getId())),
            () -> assertTrue(response.getContentAsString().contains("\"title\":\"" + news3.getTitle() + "\"")),
            () -> assertTrue(response.getContentAsString().contains("\"summary\":\"" + news3.getSummary() + "\""))
        );
    }

    @Test
    public void givenThreeNewsPage_whenGetUnreadWithValidId_thenReturnEverythingButNewsWithThatId() throws Exception {
        NewsPage news2 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE + " 2")
            .withSummary(TEST_NEWS_SUMMARY + " 2")
            .withText(TEST_NEWS_TEXT + " 2")
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .build();

        newsPageRepository.save(news2);

        NewsPage news3 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE + " 3")
            .withSummary(TEST_NEWS_SUMMARY + " 3")
            .withText(TEST_NEWS_TEXT + " 3")
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .build();

        newsPageRepository.save(news3);

        Long news3Id =  news3.getId();

        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI + "/unread")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[" + news3Id + "]")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();


        assertAll(
            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType()),

            () -> assertTrue(response.getContentAsString().contains("\"id\":" + news2.getId())),
            () -> assertTrue(response.getContentAsString().contains("\"title\":\"" + news2.getTitle() + "\"")),
            () -> assertTrue(response.getContentAsString().contains("\"summary\":\"" + news2.getSummary() + "\"")),

            () -> assertFalse(response.getContentAsString().contains("\"id\":" + news3.getId())),
            () -> assertFalse(response.getContentAsString().contains("\"title\":\"" + news3.getTitle() + "\"")),
            () -> assertFalse(response.getContentAsString().contains("\"summary\":\"" + news3.getSummary() + "\""))
        );
    }

    private boolean isNow(LocalDateTime date) {
        LocalDateTime today = LocalDateTime.now();
        return date.getYear() == today.getYear() && date.getDayOfYear() == today.getDayOfYear() &&
            date.getHour() == today.getHour();
    }

}
