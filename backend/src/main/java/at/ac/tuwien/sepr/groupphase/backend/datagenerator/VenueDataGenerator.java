package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;

@Component

public class VenueDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_VENUES_TO_GENERATE = 5;
    private static final String TEST_LOCATION_NAME = "Test Venue";

    private final VenueRepository venueRepository;

    @Autowired
    public VenueDataGenerator(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    @Transactional
    public void generateVenues() {

        if (venueRepository.findAllTestVenues().size() > 0) {
            LOGGER.debug("venues already generated");
        } else {
            LOGGER.debug("generating {} venue entries", NUMBER_OF_VENUES_TO_GENERATE);
            for (long i = 0; i < NUMBER_OF_VENUES_TO_GENERATE; i++) {
                Venue venue = Venue.VenueBuilder.aVenue()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withLocationName(TEST_LOCATION_NAME + " " + i)
                    .build();
                LOGGER.debug("saving venue {}", venue);
                venueRepository.save(venue);
            }
        }
    }
}