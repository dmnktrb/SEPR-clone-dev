package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component

public class VenueDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_VENUES_TO_GENERATE = 5;
    private static final String TEST_LOCATION_NAME = "Test Venue";
    private static final String TEST_VENUE_STREET = "Test STREET";
    private static final String TEST_VENUE_CITY = "Test CITY";
    private static final long TEST_VENUE_ZIP = 0L;
    private static final String TEST_VENUE_COUNTRY = "TEST COUNTY";



    private final VenueRepository venueRepository;

    @Autowired
    public VenueDataGenerator(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    @Transactional
    public void generateVenues() {
        List<Venue> venuesToSave = new ArrayList<>();

        if (venueRepository.findAllTestVenues().size() > 0) {
            LOGGER.debug("venues already generated");
        } else {
            LOGGER.debug("generating {} venue entries", NUMBER_OF_VENUES_TO_GENERATE);
            for (long i = 0; i < NUMBER_OF_VENUES_TO_GENERATE; i++) {
                Venue venue = Venue.VenueBuilder.aVenue()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withName(TEST_LOCATION_NAME + " " + i)
                    .withStreet(TEST_VENUE_STREET + " " + i)
                    .withCity(TEST_VENUE_CITY + " " + i)
                    .withZipCode("0" + i)
                    .withCountry(TEST_VENUE_COUNTRY + " " + i)
                    .build();

                LOGGER.debug("saving venue {}", venue);
                venuesToSave.add(venue);
            }
            venueRepository.saveAll(venuesToSave);
        }
    }
}