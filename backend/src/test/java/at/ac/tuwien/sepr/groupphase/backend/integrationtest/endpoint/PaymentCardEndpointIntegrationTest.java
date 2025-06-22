package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentCardForPaymentDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SavedCardDisplayDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.PaymentCard;
import at.ac.tuwien.sepr.groupphase.backend.repository.ApplicationUserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PaymentCardRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class PaymentCardEndpointIntegrationTest {

    @Autowired
    private PaymentCardRepository paymentCardRepository;

    @Autowired
    private ApplicationUserRepository applicationUserRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final static String TEST_EMAIL = "test@test.com";

    private final static Long TEST_CARD_NUMBER = 5555555555554444L;

    @BeforeEach
    public void setup() {
        paymentCardRepository.deleteAll();
        applicationUserRepository.deleteAll();

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail(TEST_EMAIL)
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );

        PaymentCard paymentCard = PaymentCard.PaymentCardBuilder.aPaymentCard()
            .withCardNumber(TEST_CARD_NUMBER)
            .withCvvNumber(123L)
            .withCardHolderName("Test Test")
            .withExpiryDate(LocalDate.now().plusYears(5))
            .withApplicationUser(applicationUser)
            .build();

        paymentCardRepository.save(paymentCard);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void saveNewCard_WithValidCredentialsAndUser_returns200AndAddsToRepository() throws Exception {
        PaymentCardForPaymentDto dto = new PaymentCardForPaymentDto("test test", 5500000000000004L,123L,LocalDate.now().plusYears(5));

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(post("/api/v1/paymentCard")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertTrue(countAfter > countBefore);
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void saveNewCard_WithValidCredentialsAndInvalidUser_returns404() throws Exception {
        PaymentCardForPaymentDto dto = new PaymentCardForPaymentDto("test test", 5500000000000004L,123L,LocalDate.now().plusYears(5));

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(post("/api/v1/paymentCard")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isNotFound())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertEquals(countAfter, countBefore);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void saveNewCard_WithInvalidCredentialsAndValidUser_returns400() throws Exception {
        PaymentCardForPaymentDto dto = new PaymentCardForPaymentDto("test test", 5500005000000004L,123L,LocalDate.now().minusYears(5));

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(post("/api/v1/paymentCard")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertEquals(countAfter, countBefore);
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void deleteCard_withValidIdAndUser_returns200andDeletesCard() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(delete("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isOk())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertAll(
            () -> Assertions.assertTrue(countBefore > countAfter),
            ()  -> Assertions.assertNull(paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER))
        );
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void deleteCard_withInvalidIdAndValidUser_returns404() throws Exception {

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(delete("/api/v1/paymentCard/{id}", -100L))
            .andExpect(status().isNotFound())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertAll(
            () -> Assertions.assertEquals(countBefore, countAfter),
            ()  -> Assertions.assertNotEquals(null, paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER))
        );
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void deleteCard_withValidIdAndNonExistingUser_returns404() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        int countBefore = paymentCardRepository.findAll().size();

        mockMvc.perform(delete("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isNotFound())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertAll(
            () -> Assertions.assertEquals(countBefore, countAfter),
            ()  -> Assertions.assertNotEquals(null, paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER))
        );
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void deleteCard_withValidIdAndInvalidUser_returns400() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        int countBefore = paymentCardRepository.findAll().size();

        ApplicationUser applicationUser = applicationUserRepository.save(
            ApplicationUser.Builder.anApplicationUser()
                .withFirstName("Test")
                .withLastName("Test")
                .withEmail("INVALID")
                .withPassword("123456789")
                .withBanned(false)
                .withLoyaltyPoints(0)
                .withAdmin(false)
                .withReadNews(List.of())
                .withCountry("Austria")
                .withCity("Vienna")
                .withStreet("Example Street")
                .withHouseNr("1/a")
                .withZipCode(1010)
                .withFailedLoginAttempts(0)
                .build()
        );

        mockMvc.perform(delete("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isBadRequest())
            .andReturn();

        int countAfter = paymentCardRepository.findAll().size();

        Assertions.assertAll(
            () -> Assertions.assertEquals(countBefore, countAfter),
            ()  -> Assertions.assertNotEquals(null, paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER))
        );
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void getCard_withValidIdAndUser_returns200andReturnsCard() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        PaymentCardForPaymentDto response = objectMapper.readValue(jsonResponse, PaymentCardForPaymentDto.class);

        PaymentCard toExpect = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER);

        Assertions.assertAll(
            () -> Assertions.assertEquals(toExpect.getCardNumber(),response.cardNumber()),
            () -> Assertions.assertEquals(toExpect.getCvvNumber(),response.cvvNumber()),
            () -> Assertions.assertEquals(toExpect.getCardHolderName(),response.cardHolderName())
        );
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void getCard_withInvalidIdAndValidUser_returns404() throws Exception {

        mockMvc.perform(get("/api/v1/paymentCard/{id}", -100L))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void getCard_withValidIdAndInvalidUser_returns400() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        applicationUserRepository.save(ApplicationUser.Builder.anApplicationUser()
            .withFirstName("Test")
            .withLastName("Test")
            .withEmail("INVALID")
            .withPassword("123456789")
            .withBanned(false)
            .withLoyaltyPoints(0)
            .withAdmin(false)
            .withReadNews(List.of())
            .withCountry("Austria")
            .withCity("Vienna")
            .withStreet("Example Street")
            .withHouseNr("1/a")
            .withZipCode(1010)
            .withFailedLoginAttempts(0)
            .build()
        );


        mockMvc.perform(get("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void getCard_withValidIdAndNotExistingUser_returns404() throws Exception {
        Long id = paymentCardRepository.findByCardNumber(TEST_CARD_NUMBER).getId();

        mockMvc.perform(get("/api/v1/paymentCard/{id}", id))
            .andExpect(status().isNotFound())
            .andReturn();
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    public void getAllCards_ofValidUsers_returns200andAllCardsOfUser() throws Exception {
        List<PaymentCard> expectedCards = paymentCardRepository.findAllByApplicationUserId(applicationUserRepository.findUserByEmail(TEST_EMAIL).getId());

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/paymentCard/user"))
            .andExpect(status().isOk())
            .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        SavedCardDisplayDto[] cardArray = objectMapper.readValue(jsonResponse, SavedCardDisplayDto[].class);
        List<SavedCardDisplayDto> actualCards = Arrays.asList(cardArray);

        List<Long> actualIdList = actualCards.stream()
            .map(SavedCardDisplayDto::id)
            .toList();

        List<Long> expectedIdList = expectedCards.stream()
            .map(PaymentCard::getId)
            .toList();

        Assertions.assertIterableEquals(expectedIdList, actualIdList);
    }

    @Test
    @WithMockUser(username = "INVALID", roles = {"USER"})
    public void getAllCards_ofNotExistingUsers_returns404() throws Exception {

        mockMvc.perform(get("/api/v1/paymentCard/user"))
            .andExpect(status().isNotFound())
            .andReturn();
    }

}
