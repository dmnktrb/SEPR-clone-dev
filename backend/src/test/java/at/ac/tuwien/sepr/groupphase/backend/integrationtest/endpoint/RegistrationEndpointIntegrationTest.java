package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
public class RegistrationEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    private final String BASE_URI = "/api/v1/register";

    @BeforeEach
    public void setup() {
        applicationUserRepository.deleteAll();
    }

    @Test
    public void registerWithValidData_ReturnsCreated() throws Exception {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("new@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registrationDto)))
            .andExpect(status().isCreated());
    }

    @Test
    public void registerWithExistingEmail_ReturnsConflict() throws Exception {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("new@example.com")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        mockMvc.perform(post(BASE_URI)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registrationDto)));

        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registrationDto)))
            .andExpect(status().isConflict());
    }

    @Test
    public void registerWithPasswordMismatch_ReturnsUnprocessableEntity() throws Exception {
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("new@example.com")
            .withPassword("password1")
            .withConfirmPassword("password2")
            .build();

        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registrationDto)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    public void registerWithInvalidEmail_ReturnsBadRequest() throws Exception {
        // Arrange
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
            .withFirstName("New")
            .withLastName("User")
            .withEmail("notAnEmail")
            .withPassword("password")
            .withConfirmPassword("password")
            .build();

        mockMvc.perform(post(BASE_URI)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registrationDto)))
            .andExpect(status().isBadRequest());
    }
}