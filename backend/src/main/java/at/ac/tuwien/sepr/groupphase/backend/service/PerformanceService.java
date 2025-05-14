package at.ac.tuwien.sepr.groupphase.backend.service;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;

import java.util.List;

public interface PerformanceService {

    /**
     * Returns all Performances that take place in a given venue.
     *
     * @param venueId the id of the venue the performances should be in
     * @return all Performances as a list that take place in a given venue
     */
    List<SimplePerformanceDto> getAllPerformancesOfVenue(Long venueId);
}
