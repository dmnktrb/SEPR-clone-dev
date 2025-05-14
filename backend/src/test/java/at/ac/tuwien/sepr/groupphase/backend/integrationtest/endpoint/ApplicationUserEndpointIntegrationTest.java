package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.ADMIN_ROLES;
import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.ADMIN_USER;
import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.APPLICATIONUSER_BASE_URI;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class ApplicationUserEndpointIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationUserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenizer jwtTokenizer;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private NewsPageRepository newsPageRepository;

    private static final String EXAMPLE_MAIL = "example@example.com";

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        ApplicationUser applicationUser = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Lorem")
            .withLastName("Ipsum")
            .withEmail(EXAMPLE_MAIL)
            .withPassword("123")
            .build();

        userRepository.save(applicationUser);
    }

    @Test
    public void givenUserWithNoReadNews_thenMarkValidNewsAsRead_marksNewsAsRead() throws Exception {

        NewsPage news = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle("Example")
            .withText("Example Text")
            .withSummary("Example Summary")
            .withPublishedAt(LocalDateTime.of(2000,01,01, 00, 00))
            .build();

        newsPageRepository.save(news);

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", EXAMPLE_MAIL, news.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser updatedUser = userRepository.findUserByEmail(EXAMPLE_MAIL);

        Assertions.assertAll(
            () -> Assertions.assertNotNull(updatedUser.getReadNews()),
            () -> Assertions.assertEquals(1, updatedUser.getReadNews().size()),
            () -> Assertions.assertEquals(news.getId(), updatedUser.getReadNews().get(0).getId())
        );
    }

    @Test
    public void givenNothing_thenMarkValidNewsAsReadWithWrongEmail_returns404() throws Exception {
        NewsPage news = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle("Example")
            .withText("Example Text")
            .withSummary("Example Summary")
            .withPublishedAt(LocalDateTime.of(2000,01,01, 00, 00))
            .build();

        newsPageRepository.save(news);

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", "wrongEmail@email.com", news.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        Assertions.assertAll(
            () ->  Assertions.assertEquals(404, response.getStatus()),
            () -> Assertions.assertTrue(response.getContentAsString().contains("Could not find the user with the email address wrongEmail@email.com"))
        );
    }

    @Test
    public void givenUser_thenMarkNotValidNewsAsRead_returns404() throws Exception {

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", EXAMPLE_MAIL, -100L)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        Assertions.assertAll(
            () ->  Assertions.assertEquals(404, response.getStatus()),
            () -> Assertions.assertTrue(response.getContentAsString().contains("Could not find newsPage with id -100"))
        );
    }
}
