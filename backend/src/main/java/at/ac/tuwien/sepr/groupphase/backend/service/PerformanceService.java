package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceSeatingPlanDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.stream.Stream;
import java.util.List;


public interface PerformanceService {

    /**
     * Returns all Performances that take place in a given venue.
     *
     * @param venueId the id of the venue the performances should be in
     * @return all Performances as a list that take place in a given venue
     */
    List<SimplePerformanceDto> getAllPerformancesOfVenue(Long venueId);

    /**
     * Get Perormance Information according to certain filters.
     *
     * @param filters filters to query according to user preferences
     * @return Stream of Performances that match the filters
     */
    Stream<PerformanceInfoDto> getPerformancesByFilters(SearchForPerformanceDto filters) throws ValidationException;

    /**
     * Gets a list of all Performances that are part of an event.
     *
     * @param eventId the event id of the event we want to get the performances of
     * @return a list of all performances
     */
    List<SimplePerformanceDto> getAllPerformancesOfEvent(Long eventId);

    void ResetSeatsAfterOrderCancellation(Long PerformanceId);

    /**
     * Retuns the info that will be displayed at the searing page.
     *
     * @param performanceId the performance id of the performance
     * @return a PerformanceSeatingPlanDto of the performance
     * @throws NotFoundException if the performance could not be found
     */
    PerformanceSeatingPlanDto getPerformanceSeatSelectionInfos(Long performanceId) throws NotFoundException;
}
