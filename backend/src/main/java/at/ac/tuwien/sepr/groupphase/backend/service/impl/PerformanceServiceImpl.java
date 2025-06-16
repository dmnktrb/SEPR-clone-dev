package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceSeatingPlanDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.PerformanceValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.SeatCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class PerformanceServiceImpl implements PerformanceService {
    private final PerformanceRepository performanceRepository;


    private final PerformanceValidator validator;
    private final PerformanceMapper performanceMapper;
    private final EventMapper eventMapper;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final FloorplanRepository floorplanRepository;
    private final SeatRepository seatRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public PerformanceServiceImpl(
        PerformanceRepository performanceRepository,
        PerformanceMapper performanceMapper, EventMapper eventMapper,
        PerformanceValidator validator, EventRepository eventRepository,
        VenueRepository venueRepository,
        FloorplanRepository floorplanRepository,
        SeatRepository seatRepository
    ) {

        this.performanceRepository = performanceRepository;
        this.performanceMapper = performanceMapper;
        this.validator = validator;
        this.eventMapper = eventMapper;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.floorplanRepository = floorplanRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    public List<SimplePerformanceDto> getAllPerformancesOfVenue(Long venueId) {
        Venue v = venueRepository.findById(venueId).orElseThrow(() -> new NotFoundException("Venue not found"));
        List<Performance> performanceList = performanceRepository.findByVenue_Id(venueId);
        List<SimplePerformanceDto> result = new ArrayList();
        performanceList.forEach(performance -> {
            Event currEvent = performance.getEvent();
            MinimalEventInfoDto mappedEvent = eventMapper.eventToMinimalEventInfoDto(currEvent);
            result.add(performanceMapper.mapPerformanceToSimplePerformanceDto(performance, mappedEvent));
        });

        return result;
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

        //to avoid null exceptions on fields where operations are applied previously
        LocalDateTime startDate = filters.startDate() != null ? filters.startDate().atStartOfDay() : null;
        LocalDateTime endDate = filters.endDate() != null ? filters.endDate().atStartOfDay() : null;
        Long maxPrice = filters.price() != null ? filters.price() * 100 : null;

        Long hallId = Optional.ofNullable(filters.hall())
            .map(floorplanRepository::getFloorplanByName)
            .map(Floorplan::getId)
            .orElse(null);

        LOGGER.info("MaxPrice{}", maxPrice);

        var performances = performanceRepository.findPerformancesByFilters(
            startDate,
            filters.startDate() != null ? startDate.toLocalDate().atTime(LocalTime.MAX) : null, //end of the day needed for query
            maxPrice,
            filters.title(),
            hallId
        );

        return performances.stream()
            //performance stream only contains performances that are not sold out, so there is always a lowest price available
            .map(performance -> performanceMapper.entityToInfoDto(performance));
    }

    @Override
    public List<SimplePerformanceDto> getAllPerformancesOfEvent(Long eventId) {
        Event e = eventRepository.findById(eventId).orElseThrow(() -> new NotFoundException("Event not found"));
        List<Performance> performanceList = performanceRepository.findByEvent(e);
        List<SimplePerformanceDto> result = new ArrayList<>();
        performanceList.forEach(performance -> {
            Event currEvent = performance.getEvent();
            MinimalEventInfoDto mappedEvent = eventMapper.eventToMinimalEventInfoDto(currEvent);
            result.add(performanceMapper.mapPerformanceToSimplePerformanceDto(performance, mappedEvent));
        });

        return result;
    }

    @Override
    public PerformanceSeatingPlanDto getPerformanceSeatSelectionInfos(Long performanceId) throws NotFoundException {
        Performance performance = performanceRepository.findById(performanceId).orElseThrow(
            () -> new NotFoundException("Performance not found")
        );
        Long floorplanId = performance.getFloorplan().getId();

        int nrOfRows = seatRepository.findMaxRowNrByFloorplanId(floorplanId);
        int nrOfCols = seatRepository.findMaxColNrByFloorplanId(floorplanId);

        int endVipRow = seatRepository.findMaxRowNrByFloorplanIdAndSeatCategory(floorplanId, SeatCategory.VIP);
        int endStandardRow = seatRepository.findMaxRowNrByFloorplanIdAndSeatCategory(floorplanId, SeatCategory.STANDARD);
        int endEconomicalRow = seatRepository.findMaxRowNrByFloorplanIdAndSeatCategory(floorplanId, SeatCategory.ECONOMICAL);

        return performanceMapper.performanceToPerformanceSeatingPlanDto(performance, nrOfCols, nrOfRows, endVipRow, endStandardRow, endEconomicalRow);
    }
}