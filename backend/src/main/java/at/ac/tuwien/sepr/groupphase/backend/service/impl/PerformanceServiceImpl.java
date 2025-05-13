package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.PerformanceValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.stream.Stream;

@Service
public class PerformanceServiceImpl implements PerformanceService {
    private final PerformanceRepository performanceRepository;
    private final PerformanceValidator validator;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static PerformanceMapper mapper;

    public PerformanceServiceImpl(PerformanceRepository performanceRepository, PerformanceMapper mapper, PerformanceValidator validator) {
        this.performanceRepository = performanceRepository;
        this.mapper = mapper;
        this.validator = validator;
    }

    /**
     * Get Perormance Information according to certain filters.
     *
     * @param filters filters to query according to user preferences
     * @return Stream of Performances that match the filters
     */
    @Override
    public Stream<PerformanceInfoDto> getPerformancesByFilters(SearchForPerformanceDto filters) throws ValidationException {
        LOGGER.info("getPerformanceByFilters {}", filters);
        validator.validateForSearch(filters);

        //to avoid null exceptions
        LocalDateTime startDate = filters.startDate() != null ? filters.startDate().atStartOfDay() : null;
        LocalDateTime endDate = filters.endDate() != null ? filters.endDate().atStartOfDay() : null;
        Long maxPrice = filters.price() != null ? filters.price() + (filters.price() / 100) * 5 : null;

        var performances = performanceRepository.findPerformancesByFilters(
            startDate,
            endDate,
            maxPrice,
            filters.eventId(),
            filters.venueId()
        );

        return performances.stream()
            //performance stream only contains performances that are not sold out, so there is always a lowest price available
            .map(performance -> mapper.entityToInfoDto(performance, performanceRepository.findMinAvailableSeatPrice(performance.getId())));
    }

}
