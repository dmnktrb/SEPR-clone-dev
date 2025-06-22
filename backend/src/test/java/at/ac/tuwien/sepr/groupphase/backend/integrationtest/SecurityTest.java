package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.BackendApplication;
import at.ac.tuwien.sepr.groupphase.backend.basetest.TestData;
import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class SecurityTest implements TestData {

    private static final List<Class<?>> mappingAnnotations = Lists.list(
        RequestMapping.class,
        GetMapping.class,
        PostMapping.class,
        PutMapping.class,
        PatchMapping.class,
        DeleteMapping.class
    );

    private static final List<Class<?>> securityAnnotations = Lists.list(
        Secured.class,
        PreAuthorize.class,
        RolesAllowed.class,
        PermitAll.class,
        DenyAll.class,
        DeclareRoles.class
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NewsPageRepository newsPageRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private List<Object> components;

    private NewsPage newsPage;


    @BeforeEach
    public void beforeEach() {
        applicationUserRepository.deleteAll();
        newsPageRepository.deleteAll();
        applicationUserRepository.flush();
        ApplicationUser admin = ApplicationUser.Builder.anApplicationUser()
            .withEmail(ADMIN_USER)
            .withFirstName("Admin")
            .withLastName("Name")
            .withPassword("Pw")
            .build();
        applicationUserRepository.save(admin);
        newsPage = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle(TEST_NEWS_TITLE)
            .withSummary(TEST_NEWS_SUMMARY)
            .withText(TEST_NEWS_TEXT)
            .withPublishedAt(TEST_NEWS_PUBLISHED_AT)
            .withImages(new ArrayList<>())
            .build();
    }

    @Test
    public void ensureSecurityAnnotationPresentForEveryEndpoint() {
        List<ImmutablePair<Class<?>, Method>> notSecured = components.stream()
            .map(AopUtils::getTargetClass)
            .filter(clazz -> clazz.getCanonicalName() != null && clazz.getCanonicalName().startsWith(BackendApplication.class.getPackageName()))
            .filter(clazz -> clazz.getAnnotation(RestController.class) != null)
            .flatMap(clazz -> Arrays.stream(clazz.getDeclaredMethods()).map(method -> new ImmutablePair<Class<?>, Method>(clazz, method)))
            .filter(pair -> Arrays.stream(pair.getRight().getAnnotations()).anyMatch(annotation -> mappingAnnotations.contains(annotation.annotationType())))
            .filter(pair -> Arrays.stream(pair.getRight().getAnnotations()).noneMatch(annotation -> securityAnnotations.contains(annotation.annotationType())))
            .toList();

        assertThat(notSecured.size())
            .as("Most rest methods should be secured. If one is really intended for public use, explicitly state that with @PermitAll. "
                + "The following are missing: \n" + notSecured.stream().map(pair -> "Class: " + pair.getLeft() + " Method: " + pair.getRight()).reduce("", (a, b) -> a + "\n" + b))
            .isZero();
    }

    @Test
    public void givenUserLoggedIn_whenFindAll_then200() throws Exception {
        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER, USER_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
            () -> assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType())
        );
    }

    @Test
    public void givenNoOneLoggedIn_whenFindAll_then200() throws Exception {
        MvcResult mvcResult = this.mockMvc.perform(get(NEWSPAGE_BASE_URI))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
    }

    @Test
    @Transactional
    public void givenAdminLoggedIn_whenPost_then201() throws Exception {
        MockMultipartFile image = new MockMultipartFile("image", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .param("id", "0")
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("eventIds", "[]")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.CREATED.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenNoOneLoggedIn_whenPost_then403() throws Exception {
        MockMultipartFile image = new MockMultipartFile("image", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .param("id", "0")
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("eventIds", "[]")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    public void givenUserLoggedIn_whenPost_then403() throws Exception {
        MockMultipartFile image = new MockMultipartFile("image", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .param("id", "0")
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("eventIds", "[]")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER, USER_ROLES))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    @Transactional
    public void givenAdminLoggedIn_whenPutUpdate_then201() throws Exception {
        NewsPage savedPage = newsPageRepository.save(newsPage);

        MockMultipartFile image = new MockMultipartFile("NewImages", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .with(req -> { req.setMethod("PUT"); return req; })
                    .param("id", String.valueOf(savedPage.getId()))
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("alreadyExistingImages", "")
                    .param("eventIds", "[]")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.CREATED.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    @Transactional
    public void givenNoOneLoggedIn_whenPutUpdate_then403() throws Exception {
        NewsPage savedPage = newsPageRepository.save(newsPage);

        MockMultipartFile image = new MockMultipartFile("NewImages", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .with(req -> { req.setMethod("PUT"); return req; })
                    .param("id", String.valueOf(savedPage.getId()))
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("alreadyExistingImages", "")
                    .param("eventIds", "[]")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
    }

    @Test
    @Transactional
    public void givenUserLoggedIn_whenPutUpdate_then403() throws Exception {
        NewsPage savedPage = newsPageRepository.save(newsPage);

        MockMultipartFile image = new MockMultipartFile("NewImages", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-content".getBytes());

        MvcResult mvcResult = this.mockMvc.perform(
                multipart(NEWSPAGE_BASE_URI)
                    .file(image)
                    .with(req -> { req.setMethod("PUT"); return req; })
                    .param("id", String.valueOf(savedPage.getId()))
                    .param("title", newsPage.getTitle())
                    .param("summary", newsPage.getSummary())
                    .param("text", newsPage.getText())
                    .param("isDraft", "false")
                    .param("filetype", "image/jpeg")
                    .param("alreadyExistingImages", "")
                    .param("eventIds", "[]")
                    .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(DEFAULT_USER, USER_ROLES))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
            )
            .andDo(print())
            .andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), mvcResult.getResponse().getStatus());
    }
}
