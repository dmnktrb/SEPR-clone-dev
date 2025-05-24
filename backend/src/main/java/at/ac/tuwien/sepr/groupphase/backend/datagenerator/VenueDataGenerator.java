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
import java.util.Arrays;
import java.util.List;

@Component

public class VenueDataGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> TEST_LOCATION_NAMES = Arrays.asList(
        "Sydney Opera House",
        "Royal Albert Hall",
        "Madison Square Garden",
        "Wembley Stadium",
        "Red Rocks Amphitheatre"
    );

    private static final List<String> TEST_VENUE_STREETS = Arrays.asList(
        "Bennelong Point",
        "Kensington Gore",
        "4 Pennsylvania Plaza",
        "London HA9 0WS",
        "18300 W Alameda Pkwy"
    );

    private static final List<String> TEST_VENUE_CITIES = Arrays.asList(
        "Sydney",
        "London",
        "New York",
        "London",
        "Morrison"
    );

    private static final List<String> TEST_VENUE_ZIP_CODES = Arrays.asList(
        "2000",
        "SW7 2AP",
        "10001",
        "HA9 0WS",
        "80465"
    );

    private static final List<String> TEST_VENUE_COUNTRIES = Arrays.asList(
        "Australia",
        "United Kingdom",
        "United States",
        "United Kingdom",
        "United States"
    );

    private static final int NUMBER_OF_VENUES_TO_GENERATE = TEST_VENUE_COUNTRIES.size();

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
            for (int i = 0; i < NUMBER_OF_VENUES_TO_GENERATE; i++) {
                Venue venue = Venue.VenueBuilder.aVenue()
                    //.withId(i * (-1) - 1) //start from -1 downwards
                    .withName(TEST_LOCATION_NAMES.get(i))
                    .withStreet(TEST_VENUE_STREETS.get(i))
                    .withCity(TEST_VENUE_CITIES.get(i))
                    .withZipCode(TEST_VENUE_ZIP_CODES.get(i))
                    .withCountry(TEST_VENUE_COUNTRIES.get(i))
                    .build();

                LOGGER.debug("saving venue {}", venue);
                venuesToSave.add(venue);
            }
            venueRepository.saveAll(venuesToSave);
        }
    }
}