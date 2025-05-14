package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("generateData")
@Order(0)
public class ArtistDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_ARTISTS_TO_GENERATE = 20;
    private static final String TEST_FIRST_NAME_PREFIX = "First";
    private static final String TEST_LAST_NAME_PREFIX = "Last";
    private static final String TEST_ARTIST_NAME_PREFIX = "Artist";

    private final ArtistRepository artistRepository;

    @Autowired
    public ArtistDataGenerator(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Transactional
    public void generateArtists() {
        LOGGER.info("=== Starting complete data generation in artists ===");
        if (artistRepository.count() > 0) {
            LOGGER.info("artists already generated");
        } else {
            LOGGER.info("generating {} artists entries", NUMBER_OF_ARTISTS_TO_GENERATE);

            // Generate solo artists
            for (long i = 0; i < NUMBER_OF_ARTISTS_TO_GENERATE / 2; i++) {
                String firstName = TEST_FIRST_NAME_PREFIX + " " + i;
                String lastName = TEST_LAST_NAME_PREFIX + " " + i;
                String artistName = firstName + " " + lastName;

                Artist artist = Artist.ArtistBuilder.anArtist()
                    //.withId(i * (-1) - 1) // start from -1 downwards
                    .withFirstName(firstName)
                    .withLastName(lastName)
                    .withArtistName(artistName)
                    .build();

                LOGGER.debug("saving solo artists {}", artist.getArtistName());
                var artist1 = artistRepository.save(artist);
                LOGGER.info("generated {} artists: ", artist1);

            }

            // Generate band artists
            for (long i = NUMBER_OF_ARTISTS_TO_GENERATE / 2; i < NUMBER_OF_ARTISTS_TO_GENERATE; i++) {
                String artistName = TEST_ARTIST_NAME_PREFIX + " " + i;

                Artist artist = Artist.ArtistBuilder.anArtist()
                    //.withId(i * (-1) - 1) // continue from solo artists
                    .withArtistName(artistName)
                    .build();

                LOGGER.debug("saving band artist {}", artist.getArtistName());
                artistRepository.save(artist);
            }
        }
    }
}