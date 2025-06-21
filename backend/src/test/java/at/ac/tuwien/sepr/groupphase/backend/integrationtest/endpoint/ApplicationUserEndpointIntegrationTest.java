package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserManagmentDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsPageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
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
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.ADMIN_ROLES;
import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.ADMIN_USER;
import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.APPLICATIONUSER_BASE_URI;
import static at.ac.tuwien.sepr.groupphase.backend.basetest.TestData.USER_ROLES;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    @Autowired
    private TicketRepository ticketRepository;

    private static final String EXAMPLE_MAIL = "example@example.com";

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        userRepository.flush();

        ApplicationUser admin = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Lorem")
            .withLastName("Ipsum")
            .withEmail(ADMIN_USER)
            .withPassword("123")
            .withAdmin(true)
            .build();

        ApplicationUser applicationUser = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Lorem")
            .withLastName("Ipsum")
            .withEmail(EXAMPLE_MAIL)
            .withPassword("123")
            .build();
        ApplicationUser applicationUser2 = ApplicationUser.Builder.anApplicationUser()
            .withEmail("active-customer@email.com")
            .withFirstName("applicationUser")
            .withLastName("2")
            .withAdmin(false)
            .withBanned(false)
            .withPassword("123")
            .build();

        ApplicationUser applicationUser3 = ApplicationUser.Builder.anApplicationUser()
            .withEmail("banned-customer@email.com")
            .withFirstName("applicationUser")
            .withLastName("3")
            .withAdmin(false)
            .withBanned(true)
            .withPassword("123")
            .build();

        ApplicationUser admin2 = ApplicationUser.Builder.anApplicationUser()
            .withEmail("admin2@email.com")
            .withFirstName("admin")
            .withLastName("2")
            .withAdmin(true)
            .withBanned(false)
            .withPassword("123")
            .build();

        userRepository.save(admin);
        userRepository.save(applicationUser);
        userRepository.save(applicationUser2);
        userRepository.save(applicationUser3);
        userRepository.save(admin2);

    }

    @Test
    public void givenUserWithNoReadNews_thenMarkValidNewsAsRead_marksNewsAsRead() throws Exception {

        NewsPage news = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle("Example")
            .withText("Example Text")
            .withSummary("Example Summary")
            .withPublishedAt(LocalDateTime.of(2000, 01, 01, 00, 00))
            .build();

        newsPageRepository.save(news);

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", EXAMPLE_MAIL, news.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        ApplicationUser updatedUser = userRepository.findUserByEmail(EXAMPLE_MAIL);

        assertAll(
            () -> assertNotNull(updatedUser.getReadNews()),
            () -> assertEquals(1, updatedUser.getReadNews().size()),
            () -> assertEquals(news.getId(), updatedUser.getReadNews().get(0).getId())
        );
    }

    @Test
    public void givenNothing_thenMarkValidNewsAsReadWithWrongEmail_returns404() throws Exception {
        NewsPage news = NewsPage.NewsPageBuilder.aNewsPage()
            .withTitle("Example")
            .withText("Example Text")
            .withSummary("Example Summary")
            .withPublishedAt(LocalDateTime.of(2000, 01, 01, 00, 00))
            .build();

        newsPageRepository.save(news);

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", "wrongEmail@email.com", news.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(404, response.getStatus()),
            () -> assertTrue(response.getContentAsString().contains("Could not find the user with the email address wrongEmail@email.com"))
        );
    }

    @Test
    public void givenUser_thenMarkNotValidNewsAsRead_returns404() throws Exception {

        MvcResult mvcResult = this.mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/readNews/{email}/{newsPageId}", EXAMPLE_MAIL, -100L)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();

        MockHttpServletResponse response = mvcResult.getResponse();

        assertAll(
            () -> assertEquals(404, response.getStatus()),
            () -> assertTrue(response.getContentAsString().contains("Could not find newsPage with id -100"))
        );
    }

    @Test
    public void whenGetUserDataWithValidAuth_thenReturnUserData() throws Exception {
        String responseContent = mockMvc.perform(get(APPLICATIONUSER_BASE_URI + "/userData")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(EXAMPLE_MAIL, USER_ROLES)))
            .andReturn()
            .getResponse()
            .getContentAsString();

        var userData = objectMapper.readValue(responseContent, at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto.class);

        assertAll(
            () -> assertEquals("Lorem", userData.firstName()),
            () -> assertEquals("Ipsum", userData.lastName()),
            () -> assertEquals(EXAMPLE_MAIL, userData.email())
        );
    }

    @Test
    void whenUpdateUserDataWithValidData_thenReturns201() throws Exception {
        UserUpdateDto updateDto = new UserUpdateDto(
            "Maximilian",
            "Mustermann",
            "Vienna",
            "Hauptstrasse",
            "15",
            1010,
            "Austria"
        );

        String requestJson = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/updateData")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(EXAMPLE_MAIL, USER_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isCreated());

        ApplicationUser updatedUser = userRepository.findUserByEmail(EXAMPLE_MAIL);

        assertAll(
            () -> assertEquals("Maximilian", updatedUser.getFirstName()),
            () -> assertEquals("Mustermann", updatedUser.getLastName()),
            () -> assertEquals("Vienna", updatedUser.getCity()),
            () -> assertEquals("Hauptstrasse", updatedUser.getStreet()),
            () -> assertEquals("15", updatedUser.getHouseNr()),
            () -> assertEquals(1010, updatedUser.getZipCode()),
            () -> assertEquals("Austria", updatedUser.getCountry())
        );
    }

    @Test
    public void givenAdminUser_whenBanNonExistentUser_thenReturns404() throws Exception {
        // Arrange
        Long nonExistentId = 999L;

        // Act & Assert
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/banUser/{id}", nonExistentId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenAdminUser_whenBanSelf_thenReturns409() throws Exception {
        // Arrange
        // Get admin user ID
        ApplicationUser adminUser = userRepository.findUserByEmail(ADMIN_USER);

        // Act & Assert
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/banUser/{id}", adminUser.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isConflict());
    }

    @Test
    public void givenAdminUser_whenBanLastAdmin_thenReturns409() throws Exception {
        // Arrange
        // Create another admin user
        ApplicationUser anotherAdmin = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Another")
            .withLastName("Admin")
            .withEmail("admin2@example.com")
            .withPassword("123")
            .withAdmin(true)
            .build();
        userRepository.save(anotherAdmin);

        // Ban all other admins first
        ApplicationUser mainAdmin = userRepository.findUserByEmail(ADMIN_USER);
        mainAdmin.setBanned(true);
        userRepository.save(mainAdmin);

        // Act & Assert - Trying to ban the last remaining admin
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/banUser/{id}", anotherAdmin.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(anotherAdmin.getEmail(), ADMIN_ROLES)))
            .andExpect(status().isConflict());
    }

    @Test
    public void givenAdminUser_whenBanRegularUser_thenUserGetsBanned() throws Exception {
        // Arrange
        // Create a fresh regular user to ban
        ApplicationUser userToBan = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Regular")
            .withLastName("User")
            .withEmail("regular@example.com")
            .withPassword("123")
            .withAdmin(false)
            .withBanned(false)
            .build();
        userRepository.save(userToBan);

        // Get admin user (should be created in setup)
        ApplicationUser admin = userRepository.findUserByEmail(ADMIN_USER);
        assertNotNull(admin, "Admin user should exist");
        assertNotEquals(admin.getId(), userToBan.getId(), "Should not be banning self");

        // Act
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/banUser/{id}", userToBan.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isOk());

        // Assert
        ApplicationUser bannedUser = userRepository.findById(userToBan.getId()).orElseThrow();
        assertTrue(bannedUser.isBanned(), "User should be banned");
    }

    @Test
    public void givenAdminUser_whenUnbanNonExistentUser_thenReturns404() throws Exception {
        // Arrange
        Long nonExistentId = 999L;

        // Act & Assert
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/unbanUser/{id}", nonExistentId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenRegularUser_whenTryToBanUser_thenReturns403() throws Exception {
        // Arrange
        ApplicationUser regularUser = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Regular")
            .withLastName("User")
            .withEmail("regular@example.com")
            .withPassword("123")
            .withAdmin(false)
            .build();
        userRepository.save(regularUser);

        ApplicationUser userToBan = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Target")
            .withLastName("User")
            .withEmail("target@example.com")
            .withPassword("123")
            .build();
        userRepository.save(userToBan);

        // Act & Assert
        mockMvc.perform(put(APPLICATIONUSER_BASE_URI + "/banUser/{id}", userToBan.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(regularUser.getEmail(), USER_ROLES)))
            .andExpect(status().isForbidden());
    }

    @Test
    public void givenAdminUser_whenDeleteUserById_thenUserIsDeleted() throws Exception {
        // Arrange
        // Create a regular user to delete
        ApplicationUser userToDelete = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("ToDelete")
            .withLastName("User")
            .withEmail("delete@example.com")
            .withPassword("123")
            .withAdmin(false)
            .build();
        userRepository.save(userToDelete);

        // Ensure another admin exists
        ApplicationUser anotherAdmin = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Another")
            .withLastName("Admin")
            .withEmail("admin2@example.com")
            .withPassword("123")
            .withAdmin(true)
            .build();
        userRepository.save(anotherAdmin);

        // Act
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/{id}", userToDelete.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNoContent());

        // Assert
        assertFalse(userRepository.existsById(userToDelete.getId()), "User should be deleted");
    }

    @Test
    public void givenAdminUser_whenDeleteNonExistentUserById_thenReturns404() throws Exception {
        // Arrange
        Long nonExistentId = 999L;

        // Act & Assert
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/{id}", nonExistentId)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenAdminUser_whenDeleteLastAdminById_thenReturns409() throws Exception {
        // Arrange
        // Get the admin user created in setup
        ApplicationUser adminUser = userRepository.findUserByEmail(ADMIN_USER);

        // Act & Assert
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/{id}", adminUser.getId())
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isConflict());
    }

    @Test
    public void givenRegularUser_whenAttemptToDeleteUserById_thenReturns403() throws Exception {
        // Arrange
        ApplicationUser regularUser = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Regular")
            .withLastName("User")
            .withEmail("regular@example.com")
            .withPassword("123")
            .withAdmin(false)
            .build();
        userRepository.save(regularUser);

        // Act & Assert
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/{id}", 1L)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(regularUser.getEmail(), USER_ROLES)))
            .andExpect(status().isForbidden());
    }

    @Test
    public void givenAdminUser_whenDeleteUserByEmail_thenUserIsDeleted() throws Exception {
        // Arrange
        String userEmail = "deletebyemail@example.com";
        ApplicationUser userToDelete = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("ToDelete")
            .withLastName("ByEmail")
            .withEmail(userEmail)
            .withPassword("123")
            .withAdmin(false)
            .build();
        userRepository.save(userToDelete);

        // Ensure another admin exists
        ApplicationUser anotherAdmin = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Another")
            .withLastName("Admin")
            .withEmail("admin3@example.com")
            .withPassword("123")
            .withAdmin(true)
            .build();
        userRepository.save(anotherAdmin);

        // Act
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/delete/{email}", userEmail)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNoContent());

        // Assert
        assertFalse(userRepository.existsByEmailIgnoreCase(userEmail), "User should be deleted");
    }

    @Test
    public void givenAdminUser_whenDeleteNonExistentUserByEmail_thenReturns404() throws Exception {
        // Arrange
        String nonExistentEmail = "nonexistent@example.com";

        // Act & Assert
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/delete/{email}", nonExistentEmail)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isNotFound());
    }

    @Test
    public void givenAdminUser_whenDeleteLastAdminByEmail_thenReturns409() throws Exception {
        // Arrange
        // Get the admin user created in setup
        String adminEmail = ADMIN_USER;

        // Act & Assert
        mockMvc.perform(delete(APPLICATIONUSER_BASE_URI + "/delete/{email}", adminEmail)
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andExpect(status().isConflict());
    }

    @Test
    public void givenValidUser_whenGettingLoyaltyPoints_getsLoyaltyPoints() throws Exception {
        ApplicationUser user = applicationUserRepository.findUserByEmail(EXAMPLE_MAIL);
        user.setLoyaltyPoints(500);
        applicationUserRepository.save(user);

        MvcResult mvcResult = mockMvc.perform(get(APPLICATIONUSER_BASE_URI + "/loyaltyPoints")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(EXAMPLE_MAIL, USER_ROLES)))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        int response = objectMapper.readValue(jsonResponse, int.class);
        assertAll(
            () -> assertEquals(user.getLoyaltyPoints(),response),
            () -> assertEquals(500, response)
        );
    }

    @Test
    void searchUsers_noFilters_returnsAllExceptCurrentUser() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, null, null);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(4, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER)))
        );
    }

    @Test
    void searchUsers_withEmailFilter_returnsActiveUser() throws Exception {
        SearchForUserDto dto = new SearchForUserDto("active-", null, null);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertEquals("active-customer@email.com", result.getFirst().email()),
            () -> assertEquals("active", result.getFirst().status())
        );
    }

    @Test
    void searchUsers_withEmailFilter_returnsBannedUser() throws Exception {
        SearchForUserDto dto = new SearchForUserDto("banned-", null, null);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertEquals("banned-customer@email.com", result.getFirst().email()),
            () -> assertEquals("banned", result.getFirst().status())
        );
    }

    @Test
    void searchUsers_withAdminFilter_returnsOneAdmin() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, true, null);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertEquals("admin2@email.com", result.getFirst().email()),
            () -> assertEquals("admin", result.getFirst().role())
        );
    }

    @Test
    void searchUsers_withTrueBannedFilter_returnsOneUser() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, null, true);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertEquals("banned-customer@email.com", result.getFirst().email()),
            () -> assertEquals("banned", result.getFirst().status())
        );
    }

    @Test
    void searchUsers_withFalseBannedFilter_returnsThreeUsers() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, null, false);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(3, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertTrue(result.stream().allMatch(u -> "active".equals(u.status())))
        );
    }

    @Test
    void searchUsers_withFalseBannedAndFalseAdminFilter_returnsTwoUsers() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, false, false);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(2, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertTrue(result.stream().allMatch(u -> "active".equals(u.status()))),
            () -> assertTrue(result.stream().allMatch(u -> "customer".equals(u.role())))
        );
    }

    @Test
    void searchUsers_withEmailAndFalseBannedAndFalseAdminFilter_returnsOneUsers() throws Exception {
        SearchForUserDto dto = new SearchForUserDto("active-", false, false);

        MvcResult mvcResult = mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        List<UserManagmentDataDto> result = getUserListFromResponse(mvcResult);

        assertAll(
            () -> assertEquals(1, result.size()),
            () -> assertFalse(result.stream().anyMatch(u -> u.email().equals(ADMIN_USER))),
            () -> assertEquals("active-customer@email.com", result.getFirst().email()),
            () -> assertEquals("active", result.getFirst().status())
        );
    }

    @Test
    void searchUsers_withoutBeingAdmin_returnsForbidden() throws Exception {
        SearchForUserDto dto = new SearchForUserDto(null, true, false);

        mockMvc.perform(post(APPLICATIONUSER_BASE_URI + "/searchedUsers/WithoutCurrent")
                .header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(EXAMPLE_MAIL, USER_ROLES))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isForbidden());
    }


    private List<UserManagmentDataDto> getUserListFromResponse(MvcResult mvcResult) throws Exception {
        String json = mvcResult.getResponse().getContentAsString();
        return Arrays.asList(objectMapper.readValue(json, UserManagmentDataDto[].class));
    }



}
