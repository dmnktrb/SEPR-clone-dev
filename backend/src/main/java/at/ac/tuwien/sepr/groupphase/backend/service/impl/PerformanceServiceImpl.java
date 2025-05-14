package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;

import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.PerformanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Service
public class PerformanceServiceImpl implements PerformanceService {
    private final PerformanceRepository performanceRepository;
    private final PerformanceMapper performanceMapper;
    private final EventMapper eventMapper;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public PerformanceServiceImpl(PerformanceRepository performanceRepository, PerformanceMapper performanceMapper, EventMapper eventMapper) {
        this.performanceRepository = performanceRepository;
        this.performanceMapper = performanceMapper;
        this.eventMapper = eventMapper;
    }

    @Override
    public List<SimplePerformanceDto> getAllPerformancesOfVenue(Long venueId) {
        List<Performance> performanceList = performanceRepository.findByVenue_Id(venueId);
        List<SimplePerformanceDto> result = new ArrayList();
        performanceList.forEach(performance -> {
            Event currEvent = performance.getEvent();
            MinimalEventInfoDto mappedEvent = eventMapper.eventToMinimalEventInfoDto(currEvent);
            result.add(performanceMapper.mapPerformanceToSimplePerformanceDto(performance, mappedEvent));
        });

        return result;
    }
}
