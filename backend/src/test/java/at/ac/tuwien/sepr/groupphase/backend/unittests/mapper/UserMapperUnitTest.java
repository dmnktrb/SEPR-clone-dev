package at.ac.tuwien.sepr.groupphase.backend.unittests.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserMapperUnitTest {



    @Autowired
    private ApplicationUserMapper applicationUserMapper;

    private ApplicationUser applicationUser;

    @Test
    void givenValidUser_whenMappedToUserDataDto_thenFieldsAreCorrectlyMapped() {
        ApplicationUser user = ApplicationUser.Builder.anApplicationUser()
            .withFirstName("John")
            .withLastName("Doe")
            .withEmail("john.doe@example.com")
            .withCity("Vienna")
            .withStreet("Main Street")
            .withHouseNr("12A")
            .withZipCode(1010)
            .withCountry("Austria")
            .build();

        UserDataDto dto = applicationUserMapper.applicationUserToUserDataDto(user);

        assertAll(
            () -> assertThat(dto).isNotNull(),
            () -> assertThat(dto.firstName()).isEqualTo("John"),
            () -> assertThat(dto.lastName()).isEqualTo("Doe"),
            () -> assertThat(dto.email()).isEqualTo("john.doe@example.com"),
            () -> assertThat(dto.city()).isEqualTo("Vienna"),
            () -> assertThat(dto.street()).isEqualTo("Main Street"),
            () -> assertThat(dto.houseNr()).isEqualTo("12A"),
            () -> assertThat(dto.zipCode()).isEqualTo(1010),
            () -> assertThat(dto.country()).isEqualTo("Austria")
        );
    }
}
