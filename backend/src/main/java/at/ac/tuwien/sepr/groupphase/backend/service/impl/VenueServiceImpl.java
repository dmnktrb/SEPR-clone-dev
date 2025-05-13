package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByVenuesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueWithPerformancesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.VenueMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.VenueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VenueServiceImpl implements VenueService {
    private final VenueRepository venueRepository;
    private final PerformanceRepository performanceRepository;
    private final VenueMapper venueMapper;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public VenueServiceImpl(VenueRepository venueRepository, PerformanceRepository performanceRepository, VenueMapper venueMapper) {
        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
        this.venueMapper = venueMapper;
    }


    @Override
    public List<VenueWithPerformancesDto> filterForVenues(SearchByVenuesDto searchByVenuesDto) {

        String name;
        if (searchByVenuesDto.name() != null) {
            name = searchByVenuesDto.name();
        } else {
            name = null;
        }

        String street;
        if (searchByVenuesDto.street() != null) {
            street = searchByVenuesDto.street();
        } else {
            street = null;
        }

        String city;
        if (searchByVenuesDto.city() != null) {
            city = searchByVenuesDto.city();
        } else {
            city = null;
        }

        String country;
        if (searchByVenuesDto.country() != null) {
            country = searchByVenuesDto.country();
        } else {
            country = null;
        }

        String zipCode;
        if (searchByVenuesDto.zipCode() != null) {
            zipCode = searchByVenuesDto.zipCode();
        } else {
            zipCode = null;
        }

        List<Venue> filteredVenues = venueRepository.findByAttributes(name, street, city, country, zipCode);
        LOGGER.info("found: " + filteredVenues.size());
        List<Long> venueIds = filteredVenues.stream().map(Venue::getId).toList();

        List<Performance> performances = performanceRepository.findByVenue_IdIn(venueIds);
        Map<Long, List<Performance>> performancesByVenueId = performances.stream()
            .collect(Collectors.groupingBy(p -> p.getVenue().getId()));

        List<VenueWithPerformancesDto> result = filteredVenues.stream()
            .map(venue -> venueMapper.venueAndPerformancesToVenueWithPerformanceDto(
                venue,
                performancesByVenueId.getOrDefault(venue.getId(), Collections.emptyList())
            ))
            .toList();

        return result;
    }
}
