package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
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

    //    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private NewsPageRepository newsPageRepository;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private NewsPageMapper newsPageMapper;
//
//    @Autowired
//    private JwtTokenizer jwtTokenizer;
//
//    @Autowired
//    private SecurityProperties securityProperties;
//
//    private NewsPage newsPage = NewsPage.NewsPageBuilder.aNewsPage()
//        .withTitle(TEST_NEWS_TITLE)
//        .withSummary(TEST_NEWS_SUMMARY)
//        .withText(TEST_NEWS_TEXT)
//        .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
//        .build();
//
//    @BeforeEach
//    public void beforeEach() {
//        newsPageRepository.deleteAll();
//        newsPage = NewsPage.NewsPageBuilder.aNewsPage()
//            .withTitle(TEST_NEWS_TITLE)
//            .withSummary(TEST_NEWS_SUMMARY)
//            .withText(TEST_NEWS_TEXT)
//            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
//            .build();
//    }
//
//    @Test
//    public void givenNothing_whenFindAll_thenEmptyList() throws Exception {
//        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI)
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//
//        assertEquals(HttpStatus.OK.value(), response.getStatus());
//        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
//
//        List<SimpleNewsPageDto> simpleNewsPageDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
//            SimpleNewsPageDto[].class));
//
//        assertEquals(0, simpleNewsPageDtos.size());
//    }
//
//    @Test
//    public void givenOneNewsPage_whenFindAll_thenListWithSizeOneAndNewsPageWithAllPropertiesExceptSummary()
//        throws Exception {
//        newsPageRepository.save(newsPage);
//
//        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI)
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//
//        assertEquals(HttpStatus.OK.value(), response.getStatus());
//        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
//
//        List<SimpleNewsPageDto> simpleNewsPageDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
//            SimpleNewsPageDto[].class));
//
//        assertEquals(1, simpleNewsPageDtos.size());
//        SimpleNewsPageDto simpleNewsPageDto = simpleNewsPageDtos.get(0);
//        assertAll(
//            () -> assertEquals(newsPage.getId(), simpleNewsPageDto.getId()),
//            () -> assertEquals(TEST_NEWS_TITLE, simpleNewsPageDto.getTitle()),
//            () -> assertEquals(TEST_NEWS_SUMMARY, simpleNewsPageDto.getSummary()),
//            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleNewsPageDto.getPublishedAt())
//        );
//    }
//
//    @Test
//    public void givenOneNewsPage_whenFindById_thenNewsPageWithAllProperties() throws Exception {
//        newsPageRepository.save(newsPage);
//
//        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", newsPage.getId())
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//
//        assertAll(
//            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
//            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType())
//        );
//
//        DetailedNewsPageDto detailedNewsPageDto = objectMapper.readValue(response.getContentAsString(),
//            DetailedNewsPageDto.class);
//
//        assertEquals(newsPage, newsPageMapper.detailedNewsPageDtoToNewsPage(detailedNewsPageDto));
//    }
//
//    @Test
//    public void givenOneNewsPage_whenFindByNonExistingId_then404() throws Exception {
//        newsPageRepository.save(newsPage);
//
//        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", -1)
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
//    }
//
//    @Test
//    public void givenNothing_whenPost_thenNewsPageWithAllSetPropertiesPlusIdAndPublishedDate() throws Exception {
//        newsPage.setPublishedAt(null);
//        NewsPageInquiryDto newsPageInquiryDto = newsPageMapper.newsPageToNewsPageInquiryDto(newsPage);
//        String body = objectMapper.writeValueAsString(newsPageInquiryDto);
//
//        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI)
//            .contentType(MediaType.APPLICATION_JSON)
//            .content(body)
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//
//        assertEquals(HttpStatus.CREATED.value(), response.getStatus());
//        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());
//
//        DetailedNewsPageDto newsPageResponse = objectMapper.readValue(response.getContentAsString(),
//            DetailedNewsPageDto.class);
//
//        assertNotNull(newsPageResponse.getId());
//        assertNotNull(newsPageResponse.getPublishedAt());
//        assertTrue(isNow(newsPageResponse.getPublishedAt()));
//        newsPageResponse.setId(null);
//        newsPageResponse.setPublishedAt(null);
//        assertEquals(newsPage, newsPageMapper.detailedNewsPageDtoToNewsPage(newsPageResponse));
//    }
//
//    @Test
//    public void givenNothing_whenPostInvalid_then400() throws Exception {
//        newsPage.setTitle(null);
//        newsPage.setSummary(null);
//        newsPage.setText(null);
//        NewsPageInquiryDto newsPageInquiryDto = newsPageMapper.newsPageToNewsPageInquiryDto(newsPage);
//        String body = objectMapper.writeValueAsString(newsPageInquiryDto);
//
//        MvcResult mvcResult = this.mockMvc.perform(post(NEWSPAGE_BASE_URI)
//            .contentType(MediaType.APPLICATION_JSON)
//            .content(body)
//            .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
//            .andDo(print())
//            .andReturn();
//        MockHttpServletResponse response = mvcResult.getResponse();
//
//        assertAll(
//            () -> assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus()),
//            () -> {
//                String content = response.getContentAsString();
//                content = content.substring(content.indexOf('[') + 1, content.indexOf(']'));
//                String[] errors = content.split(",");
//                assertEquals(3, errors.length);
//            }
//        );
//    }
//
//    private boolean isNow(LocalDateTime date) {
//        LocalDateTime today = LocalDateTime.now();
//        return date.getYear() == today.getYear() && date.getDayOfYear() == today.getDayOfYear() &&
//            date.getHour() == today.getHour();
//    }


}
