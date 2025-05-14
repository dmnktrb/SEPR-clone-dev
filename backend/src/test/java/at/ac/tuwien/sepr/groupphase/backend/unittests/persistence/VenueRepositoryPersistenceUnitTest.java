package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@ExtendWith(SpringExtension.class)
@DataJpaTest
@ActiveProfiles("test")
public class VenueRepositoryPersistenceUnitTest {
    @Autowired
    private VenueRepository venueRepository;

    @Test
    @Transactional
    public void givenNothing_whenFilterForVenue_thenReturnNothing() {
        List<Venue> result = venueRepository.findByAttributes("invalid", "invalid", "invalid", "invalid", "0000");

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    @Transactional
    public void givenValidVenue_whenFilterForVenueWithNotFittingParams_thenReturnNothing() {
        Venue v = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example")
                .withCity("Example City")
                .withCountry("Example Country")
                .withStreet("Example Street")
                .withZipCode("1111")
                .build()
        );

        List<Venue> result = venueRepository.findByAttributes("invalid", "invalid", "invalid", "invalid", "0000");

        Assertions.assertAll(
            () -> Assertions.assertTrue(result.isEmpty()),
            () -> Assertions.assertFalse(result.contains(v))
        );
    }


    @Test
    @Transactional
    public void givenValidVenue_whenFilterForVenueWithFittingParams_thenReturnVenue() {
        Venue v = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example")
                .withCity("Example City")
                .withCountry("Example Country")
                .withStreet("Example Street")
                .withZipCode("1111")
                .build()
        );

        List<Venue> result = venueRepository.findByAttributes("Example", "Example Street", "Example City", "Example Country", "1111");

        Assertions.assertAll(
            () -> Assertions.assertFalse(result.isEmpty()),
            () -> Assertions.assertEquals(1, result.size()),
            () -> Assertions.assertTrue(result.contains(v))
        );
    }

    @Test
    @Transactional
    public void givenValidVenues_whenFilterForVenueWithoutParams_thenReturnAllVenues() {
        Venue v1 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example1")
                .withCity("Example City 1")
                .withCountry("Example Country 1")
                .withStreet("Example Street 1")
                .withZipCode("1111")
                .build()
        );

        Venue v2 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example 2")
                .withCity("Example City 2")
                .withCountry("Example Country 2")
                .withStreet("Example Street 2")
                .withZipCode("2222")
                .build()
        );

        Venue v3 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example3")
                .withCity("Example City 3")
                .withCountry("Example Country 3")
                .withStreet("Example Street 3")
                .withZipCode("3333")
                .build()
        );

        List<Venue> result = venueRepository.findByAttributes(null, null, null, null, null);

        Assertions.assertAll(
            () -> Assertions.assertFalse(result.isEmpty()),
            () -> Assertions.assertEquals(3, result.size()),
            () -> Assertions.assertTrue(result.contains(v1)),
            () -> Assertions.assertTrue(result.contains(v2)),
            () -> Assertions.assertTrue(result.contains(v3))
        );
    }

    @Test
    @Transactional
    public void givenValidVenues_whenFilterForVenueWithValidParams_thenReturnFittingVenues() {
        Venue v1 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example1")
                .withCity("Example City 1")
                .withCountry("Correct")
                .withStreet("Example Street 1")
                .withZipCode("1111")
                .build()
        );

        Venue v2 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example 2")
                .withCity("Example City 2")
                .withCountry("Example Country 2")
                .withStreet("Example Street 2")
                .withZipCode("2222")
                .build()
        );

        Venue v3 = venueRepository.save(
            Venue.VenueBuilder.aVenue()
                .withName("Example3")
                .withCity("Example City 3")
                .withCountry("Correct")
                .withStreet("Example Street 3")
                .withZipCode("3333")
                .build()
        );

        List<Venue> result = venueRepository.findByAttributes(null, null, null, "Correct", null);

        Assertions.assertAll(
            () -> Assertions.assertFalse(result.isEmpty()),
            () -> Assertions.assertEquals(2, result.size()),
            () -> Assertions.assertTrue(result.contains(v1)),
            () -> Assertions.assertFalse(result.contains(v2)),
            () -> Assertions.assertTrue(result.contains(v3))
        );
    }
}