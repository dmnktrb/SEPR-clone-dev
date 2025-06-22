package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageCreationResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.NewsPageMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@Rollback(true)
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class NewsPageEnpointIntegrationTest implements TestData {

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NewsPageMapper newsPageMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    private NewsPage newsPage1;
    private NewsPage newsPage2;

    @Autowired
    private ImageRepository imageRepository;

    @BeforeEach
    public void beforeEach() {
        applicationUserRepository.deleteAll();
        applicationUserRepository.flush();
        newsPageRepository.deleteAll();
        eventRepository.deleteAll();
        imageRepository.deleteAll();

        ApplicationUser admin = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Lorem")
            .withLastName("Ipsum")
            .withEmail(ADMIN_USER)
            .withPassword("123")
            .build();

        applicationUserRepository.save(admin);
        applicationUserRepository.flush();

        newsPage1 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE)
            .withSummary(TEST_NEWS_SUMMARY)
            .withText(TEST_NEWS_TEXT)
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .withIsDraft(false)
            .build();

        newsPage2 = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE + "2")
            .withSummary(TEST_NEWS_SUMMARY + "2")
            .withText(TEST_NEWS_TEXT + "2")
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .withIsDraft(false)
            .build();

        Event event1 = Event.EventBuilder.anEvent()
            .withName("Sample Event 1")
            .withCategory(Category.CONCERT)
            .withDescription("Description 1")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(1))
            .build();
        event1 = eventRepository.save(event1);

        Event event2 = Event.EventBuilder.anEvent()
            .withName("Sample Event 2")
            .withCategory(Category.OPERA)
            .withDescription("Description 2")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(2))
            .build();
        event2 = eventRepository.save(event2);

        Image image1 = Image.ImageBuilder.anImage()
            .withFiletype("image/png")
            .withData(new byte[]{1, 2, 3})
            .withNewsPage(newsPage1)
            .build();
        newsPage1.setImages(new ArrayList<>(List.of(image1)));
        newsPage1.setEvents(new HashSet<>(List.of(event1)));
        image1.setNewsPage(newsPage1);

        Image image2 = Image.ImageBuilder.anImage()
            .withFiletype("image/jpeg")
            .withData(new byte[]{4, 5, 6})
            .withNewsPage(newsPage2)
            .build();
        newsPage2.setImages(new ArrayList<>(List.of(image2)));
        newsPage1.setEvents(new HashSet<>(List.of(event2)));
        image2.setNewsPage(newsPage2);
    }


    @Test
    @Transactional
    public void givenNothing_whenFindAll_thenEmptyList() throws Exception {
        newsPageRepository.deleteAll();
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
    @Transactional
    public void givenOneNewsPage_whenFindAll_thenListWithSizeOneAndNewsPageWithAllPropertiesExceptSummary() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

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
            () -> assertEquals(newsPage1.getId(), simpleNewsPageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, simpleNewsPageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, simpleNewsPageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleNewsPageDto.getPublishedAt()),
            () -> assertFalse(simpleNewsPageDto.getIsDraft()),
            () -> assertEquals(newsPage1.getImages().getFirst().getId(), simpleNewsPageDto.getImages().get(0).getId())
        );
    }

    @Test
    @Transactional
    public void givenNothing_WhenFindAllResponseDto_thenEmptyList() throws Exception {
        newsPageRepository.deleteAll();
        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/simple")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        List<NewsPageCreationResponseDto> newsPageCreationResponseDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
            NewsPageCreationResponseDto[].class));

        assertEquals(0, newsPageCreationResponseDtos.size());
    }

    @Test
    @Transactional
    public void givenTwoEntries_WhenFindAllResponseDto_thenListWithSizeTwoAndAllProperties() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);
        newsPageRepository.save(newsPage2);
        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/simple")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        List<NewsPageCreationResponseDto> newsPageCreationResponseDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
            NewsPageCreationResponseDto[].class));

        assertAll(
            () -> assertEquals(2, newsPageCreationResponseDtos.size()),
            () -> assertTrue(newsPageCreationResponseDtos.getFirst().getTitle().contains(newsPage1.getTitle())),
            () -> assertTrue(newsPageCreationResponseDtos.getFirst().getSummary().contains(newsPage1.getSummary())),
            () -> assertFalse(newsPageCreationResponseDtos.getFirst().isDraft()),
            () -> assertTrue(Arrays.asList(newsPageCreationResponseDtos.getFirst().getImageIds()).contains(newsPage1.getImages().get(0).getId())),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, newsPageCreationResponseDtos.getFirst().getPublishedAt()),
            () -> assertTrue(newsPageCreationResponseDtos.get(1).getTitle().contains(newsPage2.getTitle())),
            () -> assertTrue(newsPageCreationResponseDtos.get(1).getSummary().contains(newsPage2.getSummary())),
            () -> assertFalse(newsPageCreationResponseDtos.get(1).isDraft()),
            () -> assertTrue(Arrays.asList(newsPageCreationResponseDtos.get(1).getImageIds()).contains(newsPage2.getImages().get(0).getId())),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, newsPageCreationResponseDtos.get(1).getPublishedAt())
        );
    }

    @Test
    @Transactional
    public void givenImageId_WhenFindImage_thenImageIsFoundWithAllProperties() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        long imageId = newsPage1.getImages().getFirst().getId();

        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/image/" + imageId)
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.IMAGE_PNG_VALUE, response.getContentType());

        byte[] imageBytes = response.getContentAsByteArray();

        assertAll(
            () -> assertNotNull(imageBytes),
            () -> assertArrayEquals(new byte[]{1, 2, 3}, imageBytes)
        );
    }

    @Test
    public void givenInvalidImageId_WhenFindImage_then422() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        long imageId = -99L;

        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/image/" + imageId)
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        String responseBody = response.getContentAsString();
        JsonNode errorJson = objectMapper.readTree(responseBody);

        assertAll(
            () -> assertEquals("Id invalid ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Valid ID is required Check Id generation in the backend!",
                errorJson.get("errors").get(0).asText())
        );
    }

    @Test
    @Transactional
    public void givenEventId_WhenFindEvent_thenEventIsFoundWithAllProperties() throws Exception {
        newsPageRepository.deleteAll();
        eventRepository.deleteAll();

        Event event = eventRepository.save(Event.EventBuilder.anEvent()
            .withName("Sample Event")
            .withCategory(Category.CONCERT)
            .withDescription("Description Test")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(1))
            .build());

        newsPage1.setEvents(Set.of(event));
        NewsPage savedNewsPage = newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/events/" + savedNewsPage.getId())
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        BasicEventInfoDto[] eventDtos = objectMapper.readValue(response.getContentAsString(), BasicEventInfoDto[].class);

        assertAll(
            () -> assertEquals(1, eventDtos.length),
            () -> assertEquals(event.getId(), eventDtos[0].id()),
            () -> assertEquals("Sample Event", eventDtos[0].title()),
            () -> assertEquals("Description Test", eventDtos[0].summary())
        );
    }


    @Test
    @Transactional
    public void givenInvalidEventId_WhenFindEvent_then422() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(
                get(NEWSPAGE_BASE_URI + "/events/" + -99)
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        String responseBody = response.getContentAsString();
        JsonNode errorJson = objectMapper.readTree(responseBody);

        assertAll(
            () -> assertEquals("Id invalid ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Valid ID is required Check Id generation in the backend!",
                errorJson.get("errors").get(0).asText())
        );
    }

    @Test
    @Transactional
    public void givenOneNewsPage_whenFindById_thenNewsPageWithAllProperties() throws Exception {
        newsPageRepository.save(newsPage1);
        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", newsPage1.getId())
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

        assertEquals(newsPage1, newsPageMapper.detailedNewsPageDtoToNewsPage(detailedNewsPageDto));
    }

    @Test
    public void givenOneNewsPage_whenFindByNonExistingId_then404() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", 99)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
    }


    @Test
    public void givenOneNewsPage_whenFindByInvalidId_then422() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}", -99)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        String responseBody = response.getContentAsString();
        JsonNode errorJson = objectMapper.readTree(responseBody);

        assertAll(
            () -> assertEquals("Id invalid ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Valid ID is required Check Id generation in the backend!",
                errorJson.get("errors").get(0).asText())
        );
    }

    @Test
    @Transactional
    public void givenTwoNewsPage_whenFindByIdSimple_thenNewsPageWithAllProperties() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);
        newsPageRepository.save(newsPage2);
        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}/simple", newsPage1.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType())
        );

        NewsPageCreationResponseDto newsPageCreationResponseDto = objectMapper.readValue(response.getContentAsString(),
            NewsPageCreationResponseDto.class);

        assertAll(
            () -> assertEquals(newsPage1.getId(), newsPageCreationResponseDto.getId()),
            () -> assertEquals(newsPage1.getTitle() ,newsPageCreationResponseDto.getTitle()),
            () -> assertEquals(newsPage1.getSummary(), newsPageCreationResponseDto.getSummary()),
            () -> assertFalse(newsPageCreationResponseDto.isDraft()),
            () -> assertEquals(newsPage1.getImages().getFirst().getId(), newsPageCreationResponseDto.getImageIds()[0]),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, newsPageCreationResponseDto.getPublishedAt())
        );
    }

    @Test
    public void givenOneNewsPage_whenFindByNonExistingIdSimple_then404() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}/simple", 99)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
    }

    @Test
    public void givenOneNewsPage_whenFindByInvalidIdSimple_then422() throws Exception {
        newsPageRepository.deleteAll();
        newsPageRepository.save(newsPage1);

        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI + "/{id}/simple", -99)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        String responseBody = response.getContentAsString();
        JsonNode errorJson = objectMapper.readTree(responseBody);

        assertAll(
            () -> assertEquals("Id invalid ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Valid ID is required Check Id generation in the backend!",
                errorJson.get("errors").get(0).asText())
        );
    }

    @Test
    @Transactional
    public void givenValidMultipartRequest_whenPost_thenNewsPageWithAllSetPropertiesPlusIdAndPublishedDate() throws Exception {
        newsPageRepository.deleteAll();
        MockMultipartFile file = new MockMultipartFile("image", "test.png", "image/png", new byte[]{1, 2, 3});
        Event event = eventRepository.save(Event.EventBuilder.anEvent()
            .withName("Event A")
            .withCategory(Category.CONCERT)
            .withDescription("An event")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(1))
            .build());

        Long eventId = event.getId();
        String eventIdsJson = objectMapper.writeValueAsString(new Long[]{eventId});

        MvcResult mvcResult = this.mockMvc.perform(multipart(NEWSPAGE_BASE_URI)
                .file(file)
                .param("id", "0")
                .param("title", newsPage1.getTitle())
                .param("summary", newsPage1.getSummary())
                .param("text", newsPage1.getText())
                .param("isDraft", String.valueOf(newsPage1.getIsDraft()))
                .param("filetype", "image/png")
                .param("eventIds", eventIdsJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.CREATED.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        DetailedNewsPageDto newsPageResponse = objectMapper.readValue(response.getContentAsString(), DetailedNewsPageDto.class);

        assertNotNull(newsPageResponse.getId());
        assertNotNull(newsPageResponse.getPublishedAt());
        assertTrue(isNow(newsPageResponse.getPublishedAt()));

        newsPageResponse.setId(null);
        newsPage1.setPublishedAt(newsPageResponse.getPublishedAt());
        assertEquals(newsPage1, newsPageMapper.detailedNewsPageDtoToNewsPage(newsPageResponse));
    }

    @Test
    public void givenInvalidMultipartRequest_whenPost_then422() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "test.png", "image/png", new byte[]{1, 2, 3});
        String eventIdsJson = objectMapper.writeValueAsString(new Long[]{1L});

        String tooLongSummary = "x".repeat(501);
        String tooLongText = "x".repeat(10001);

        MvcResult mvcResult = this.mockMvc.perform(multipart(NEWSPAGE_BASE_URI)
                .file(file)
                .param("id", "0")
                .param("title", "")
                .param("summary", tooLongSummary)
                .param("text", tooLongText)
                .param("isDraft", String.valueOf(newsPage1.getIsDraft()))
                .param("filetype", "image/png")
                .param("eventIds", eventIdsJson)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        String responseBody = response.getContentAsString();
        JsonNode errorJson = objectMapper.readTree(responseBody);

        assertAll(
            () -> assertEquals("Creation of Newspage failed ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Title is required",
                errorJson.get("errors").get(0).asText()),
            () -> assertEquals("Summary is too long! Max length is 500",
                errorJson.get("errors").get(1).asText()),
            () -> assertEquals("Text is too long! Max length is 10000",
                errorJson.get("errors").get(2).asText())
        );
    }

    @Test
    @Transactional
    public void givenValidMultipartRequest_whenPut_thenNewsPageIsUpdatedWithNewValues() throws Exception {
        newsPageRepository.deleteAll();
        eventRepository.deleteAll();
        imageRepository.deleteAll();

        Event event = eventRepository.save(Event.EventBuilder.anEvent()
            .withName("Event A")
            .withCategory(Category.CONCERT)
            .withDescription("An event")
            .withStartDate(LocalDate.now())
            .withEndDate(LocalDate.now().plusDays(1))
            .build());

        Image image = Image.ImageBuilder.anImage()
            .withFiletype("image/png")
            .withData(new byte[]{1, 2, 3})
            .build();

        newsPage1.setImages(new ArrayList<>(List.of(image)));
        newsPage1.setEvents(new HashSet<>(List.of(event)));
        image.setNewsPage(newsPage1);

        NewsPage savedPage = newsPageRepository.save(newsPage1);
        Long newsPageId = savedPage.getId();
        Long imageId = savedPage.getImages().getFirst().getId();
        Long eventId = event.getId();

        MockMultipartFile file = new MockMultipartFile("NewImages", "updated.png", "image/png", new byte[]{9, 9, 9});
        String eventIdsJson = objectMapper.writeValueAsString(new Long[]{eventId});

        MvcResult mvcResult = this.mockMvc.perform(multipart(HttpMethod.PUT, NEWSPAGE_BASE_URI)
                .file(file)
                .param("id", newsPageId.toString())
                .param("title", "Updated Title")
                .param("summary", "Updated Summary")
                .param("text", "Updated Text")
                .param("isDraft", "true")
                .param("filetype", "image/png")
                .param("eventIds", eventIdsJson)
                .param("alreadyExistingImages", imageId.toString())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.CREATED.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());

        DetailedNewsPageDto updatedNewsPage = objectMapper.readValue(response.getContentAsString(), DetailedNewsPageDto.class);

        assertAll(
            () -> assertEquals("Updated Title", updatedNewsPage.getTitle()),
            () -> assertEquals("Updated Summary", updatedNewsPage.getSummary()),
            () -> assertEquals("Updated Text", updatedNewsPage.getText()),
            () -> assertTrue(updatedNewsPage.isDraft()),
            () -> assertNotNull(updatedNewsPage.getPublishedAt())
        );
    }


    @Test
    public void givenInvalidMultipartRequest_whenPut_then422WithValidationErrors() throws Exception {
        MockMultipartFile file = new MockMultipartFile("NewImages", "invalid.png", "image/png", new byte[]{});
        String eventIdsJson = objectMapper.writeValueAsString(new Long[]{});

        String tooLongTitle = "x".repeat(101);
        String emptySummary = "";
        String tooLongText = "x".repeat(10001);

        MvcResult mvcResult = this.mockMvc.perform(multipart(HttpMethod.PUT, NEWSPAGE_BASE_URI)
                .file(file)
                .param("id", "1")
                .param("title", tooLongTitle)
                .param("summary", emptySummary)
                .param("text", tooLongText)
                .param("isDraft", "false")
                .param("filetype", "image/png")
                .param("eventIds", eventIdsJson)
                .param("alreadyExistingImages", "1")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), response.getStatus());

        JsonNode errorJson = objectMapper.readTree(response.getContentAsString());

        assertAll(
            () -> assertEquals("Update of Newspage failed ", errorJson.get("message").asText()),
            () -> assertTrue(errorJson.get("errors").isArray()),
            () -> assertEquals("Title is too long! Max length is 100", errorJson.get("errors").get(0).asText()),
            () -> assertEquals("Summary is required", errorJson.get("errors").get(1).asText()),
            () -> assertEquals("Text is too long! Max length is 10000", errorJson.get("errors").get(2).asText())
        );
    }

    @Test
    @Transactional
    public void givenDraftNewsPage_whenPublish_thenNoContentAndPublishedDateSet() throws Exception {
        newsPageRepository.deleteAll();
        newsPage1.setIsDraft(true);
        NewsPage saved = newsPageRepository.save(newsPage1);

        MvcResult result = this.mockMvc.perform(
                put(NEWSPAGE_BASE_URI + "/publish/" + saved.getId())
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), result.getResponse().getStatus());

        NewsPage updated = newsPageRepository.findById(saved.getId()).orElseThrow();
        assertAll(
            () -> assertNotNull(updated.getPublishedAt()),
            () -> assertFalse(updated.getIsDraft())
        );
    }

    @Test
    @Transactional
    public void givenNewsPageId_whenDelete_thenNewsPageRemoved() throws Exception {
        NewsPage saved = newsPageRepository.save(newsPage1);
        Long id = saved.getId();

        MvcResult result = this.mockMvc.perform(
                delete(NEWSPAGE_BASE_URI + "/" + id)
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        assertAll(
            () -> assertEquals(HttpStatus.NO_CONTENT.value(), result.getResponse().getStatus()),
            () -> assertFalse(newsPageRepository.findById(id).isPresent())
        );
    }

    @Test
    @Transactional
    public void givenImageId_whenDeleteImage_thenImageRemoved() throws Exception {
        Image image = new Image();
        image.setFiletype("image/png");
        image.setData(new byte[]{1, 2, 3});
        image.setNewsPage(newsPage1);
        newsPage1.setImages(new ArrayList<>(List.of(image)));
        NewsPage saved = newsPageRepository.save(newsPage1);
        Long imageId = saved.getImages().get(0).getId();

        MvcResult result = this.mockMvc.perform(
                delete(NEWSPAGE_BASE_URI + "/image/" + imageId)
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), result.getResponse().getStatus());
    }

    private boolean isNow(LocalDateTime date) {
        LocalDateTime today = LocalDateTime.now();
        return date.getYear() == today.getYear() && date.getDayOfYear() == today.getDayOfYear() &&
            date.getHour() == today.getHour();
    }

}
