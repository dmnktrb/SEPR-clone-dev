package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;

@Component
public class PerformanceMapper {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;

    @Autowired
    public PerformanceMapper(PerformanceRepository performanceRepository, VenueRepository venueRepository) {
        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
    }


    public SimplePerformanceDto mapPerformanceToSimplePerformanceDto(Performance performance, MinimalEventInfoDto minimalEventInfoDto) {
        if (performance == null || minimalEventInfoDto == null) {
            return null;
        }

        SimplePerformanceDto dto = new SimplePerformanceDto();
        dto.setId(performance.getId());
        dto.setDate(performance.getStartDate());
        dto.setEvent(minimalEventInfoDto);
        dto.setVenue(performance.getVenue().getName());
        dto.setFloorplanName(performance.getFloorplan().getName());

        return dto;
    }

    /**
     * Converts a {@Link Performance} entity into a {@Link PerformanceInfoDto}.
     *
     * @param performance the performance entity to convert
     * @param minPriceAvailable minimum of available seats prices
     * @return the converted {@Link PerformanceInfoDto}
     */
    public PerformanceInfoDto entityToInfoDto(Performance performance, Long minPriceAvailable) {
        LOG.trace("entityToInfoDto({})", performance);
        if (performance == null) {
            return null;
        }

        return new PerformanceInfoDto(
            performance.getId(),
            performance.getStartDate(),
            performance.getEndDate(),
            minPriceAvailable,
            performance.getEvent().getId(),
            performance.getVenue().getId(),
            performance.toString()
        );
    }

    public Performance createNewPerformanceDtoToPerformance(CreateNewPerformanceDto dto) {
        if (dto == null) {
            return null;
        }

        Performance performance = new Performance();
        performance.setStartDate(dto.startDate());
        performance.setEndDate(dto.endDate());
        performance.setEconomicalPrice(dto.economicalPrice());
        performance.setStandardPrice(dto.standardPrice());
        performance.setVipPrice(dto.vipPrice());
        performance.setStandingPrice(dto.standingPrice());

        // Make sure venue is set
        if (dto.venueId() != null) {
            Venue venue = venueRepository.findById(dto.venueId())
                .orElseThrow(() -> new IllegalArgumentException("Venue not found with id: " + dto.venueId()));
            performance.setVenue(venue);
        } else {
            throw new IllegalArgumentException("Venue ID is required");
        }

        return performance;
    }
}
