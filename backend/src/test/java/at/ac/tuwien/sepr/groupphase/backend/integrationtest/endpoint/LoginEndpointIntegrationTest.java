package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class LoginEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;


    private final String BASE_URI = "/api/v1/authentication";
    private ApplicationUser testUser;

    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();

        testUser = new ApplicationUser();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password"));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setFailedLoginAttempts(0);
        testUser.setBanned(false);
        applicationUserRepository.save(testUser);
    }

    @Test
    public void loginWithValidCredentials_ReturnsJwtToken() throws Exception {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("test@example.com")
            .withPassword("password").build();


        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
            .andExpect(status().isOk());
    }

    @Test
    public void loginWithInvalidCredentials_ReturnsUnauthorized() throws Exception {
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("nonexistent@example.com")
            .withPassword("wrongpassword").build();

        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void loginWithInvalidEmailFormat_ReturnsBadRequest() throws Exception {
        // Arrange
        UserLoginDto loginDto = UserLoginDto.UserLoginDtoBuilder.
            anUserLoginDto()
            .withEmail("notanemail")
            .withPassword("password").build();

        // Act & Assert
        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDto)))
            .andExpect(status().isBadRequest());
    }
}