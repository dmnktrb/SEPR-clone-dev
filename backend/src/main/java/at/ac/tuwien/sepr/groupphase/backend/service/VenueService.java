package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByVenuesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueWithPerformancesDto;

import java.util.List;

public interface VenueService {
    /**
     * Filters for Performances which venues fulfill given criteria.
     *
     * @param searchByVenuesDto the search criteria the venues should fulfill
     * @return a List of all Performances that fulfill the criteria of the venues
     */
    public List<VenueWithPerformancesDto> filterForVenues(SearchByVenuesDto searchByVenuesDto);
}
