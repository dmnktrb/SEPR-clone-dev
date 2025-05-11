package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.stream.Stream;

public interface PerformanceService {
    /**
     * Get Perormance Information according to certain filters.
     *
     * @param filters filters to query according to user preferences
     * @return Stream of Performances that match the filters
     */
    Stream<PerformanceInfoDto> getPerformancesByFilters(SearchForPerformanceDto filters) throws ValidationException;
}
