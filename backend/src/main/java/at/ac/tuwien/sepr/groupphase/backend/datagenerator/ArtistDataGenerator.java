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
import java.util.Arrays;
import java.util.List;

@Component
@Order(0)
public class ArtistDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> firstNames = Arrays.asList(
        "Shawn",
        "Stefani",
        "Aubrey",
        "Robyn",
        "Marshall",
        "Adele",
        "Abel",
        "Elizabeth",
        "Peter",
        "Onika"
    );

    private static final List<String> lastNames = Arrays.asList(
        "Carter",
        "Germanotta",
        "Graham",
        "Fenty",
        "Mathers",
        "Adkins",
        "Tesfaye",
        "Grant",
        "Hernandez",
        "Maraj"
    );

    private static final List<String> artistNames = Arrays.asList(
        "Jay-Z",
        "Lady Gaga",
        "Drake",
        "Rihanna",
        "Eminem",
        "Adele",
        "The Weeknd",
        "Lana Del Rey",
        "Bruno Mars",
        "Nicki Minaj"
    );

    private static int NUMBER_OF_ARTISTS_TO_GENERATE = firstNames.size();

    private final ArtistRepository artistRepository;

    @Autowired
    public ArtistDataGenerator(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Transactional
    public void generateArtists() {
        LOGGER.info("=== Starting complete data generation in artists ===");
        List<Artist> artistsToSave = new ArrayList<>();

        if (artistRepository.count() > 0) {
            LOGGER.info("artists already generated");
        } else {
            LOGGER.info("generating {} artists entries", NUMBER_OF_ARTISTS_TO_GENERATE);

            // Artists with first, last and artist name
            for (int i = 0; i < NUMBER_OF_ARTISTS_TO_GENERATE / 2; i++) {
                String firstName = firstNames.get(i);
                String lastName = lastNames.get(i);
                String artistName = artistNames.get(i);

                Artist artist = Artist.ArtistBuilder.anArtist()
                    .withFirstName(firstName)
                    .withLastName(lastName)
                    .withArtistName(artistName)
                    .build();

                var artist1 = artistsToSave.add(artist);
            }

            // Artists with only artistName
            for (int i = NUMBER_OF_ARTISTS_TO_GENERATE / 2; i < NUMBER_OF_ARTISTS_TO_GENERATE; i++) {
                String artistName = artistNames.get(i);

                Artist artist = Artist.ArtistBuilder.anArtist()
                    .withArtistName(artistName)
                    .build();

                LOGGER.debug("saving band artist {}", artist.getArtistName());
                artistsToSave.add(artist);
            }
            artistRepository.saveAll(artistsToSave);
        }
    }
}