package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceSeatingPlanDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.aspectj.weaver.ast.Not;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Component
public class PerformanceMapper {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository performanceRepository;
    private final VenueRepository venueRepository;
    private final ArtistRepository artistRepository;
    private final FloorplanRepository floorplanRepository;
    private final EventRepository eventRepository;

    @Autowired
    public PerformanceMapper(
        PerformanceRepository performanceRepository,
        VenueRepository venueRepository,
        ArtistRepository artistRepository,
        FloorplanRepository floorplanRepository,
        EventRepository eventRepository) {

        this.performanceRepository = performanceRepository;
        this.venueRepository = venueRepository;
        this.artistRepository = artistRepository;
        this.floorplanRepository = floorplanRepository;
        this.eventRepository = eventRepository;
    }


    public SimplePerformanceDto mapPerformanceToSimplePerformanceDto(Performance performance, MinimalEventInfoDto minimalEventInfoDto) {
        if (performance == null || minimalEventInfoDto == null) {
            return null;
        }

        SimplePerformanceDto dto = new SimplePerformanceDto();
        dto.setId(performance.getId());
        dto.setDate(performance.getStartDate());
        dto.setEndDate(performance.getEndDate());
        dto.setEvent(minimalEventInfoDto);
        dto.setVenue(performance.getVenue().getName());
        dto.setFloorplanName(performance.getFloorplan().getName());
        dto.setEconomicalPrice(performance.getEconomicalPrice());
        dto.setStandardPrice(performance.getStandardPrice());
        dto.setVipPrice(performance.getVipPrice());
        dto.setStandingPrice(performance.getStandingPrice());

        return dto;
    }

    /**
     * Converts a {@Link Performance} entity into a {@Link PerformanceInfoDto}.
     *
     * @param performance the performance entity to convert
     * @return the converted {@Link PerformanceInfoDto}
     */
    public PerformanceInfoDto entityToInfoDto(Performance performance) {
        LOG.trace("entityToInfoDto({})", performance);
        if (performance == null) {
            return null;
        }

        return new PerformanceInfoDto(
            performance.getId(),
            performance.getEvent().getName(),
            performance.getStartDate(),
            performance.getEndDate(),
            performanceRepository.findMinAvailableSeatPrice(performance.getId()),
            performance.getVenue().getName(),
            performance.getFloorplan().getName(),
            performance.getEconomicalPrice(),
            performance.getStandardPrice(),
            performance.getVipPrice(),
            performance.getStandingPrice()
        );
    }

    /**
     * Converts a {@Link CreateNewPerformanceDto} Dto into a {@Link Performace}.
     *
     * @param dto the dto which should be converted into the entity
     * @return the converted {@Link Performance}
     */
    public Performance createNewPerformanceDtoToPerformance(CreateNewPerformanceDto dto) throws IllegalArgumentException, NotFoundException {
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
        Venue venue = venueRepository.findById(dto.venueId())
            .orElseThrow(() -> new NotFoundException("Venue not found with id: " + dto.venueId()));
        performance.setVenue(venue);

        Floorplan floorplan = floorplanRepository.findByName(dto.floorplan())
            .orElseThrow(() -> new NotFoundException("Floorplan not found with name: " + dto.floorplan()));
        performance.setFloorplan(floorplan);

        if (!dto.artistIds().isEmpty()) {
            List<Long> missingIds = dto.artistIds().stream()
                .filter(id -> !artistRepository.existsById(id))
                .toList();

            if (!missingIds.isEmpty()) {
                throw new NotFoundException("Artists not found with IDs: " + missingIds);
            }

            // Then get references
            List<Artist> artists = dto.artistIds().stream()
                .map(artistRepository::getReferenceById)
                .toList();

            performance.setArtists(artists);
        } else {
            throw new IllegalArgumentException("At least one artist ID is required");
        }

        return performance;
    }

    /**
     * Converts a {@Link Performance} entity into a {@Link PerformanceSeatingPlanDto}.
     *
     * @param p the performance entity to convert
     * @param numCols the number of cols the floor of the performance has
     * @param numRows the number of rows the floor of the performance has
     * @return the converted {@Link PerformanceSeatingPlanDto}
     */
    public PerformanceSeatingPlanDto performanceToPerformanceSeatingPlanDto(Performance p, int numCols, int numRows, int endVipRow, int endStandardRow, int endEconomicalRow) {
        return new PerformanceSeatingPlanDto(
            p.getEvent().getName(),
            p.getStartDate(),
            p.getEndDate(),
            p.getVenue().toString(),
            p.getFloorplan().getName(),
            p.getEconomicalPrice(),
            p.getStandardPrice(),
            p.getVipPrice(),
            p.getStandingPrice(),
            numCols,
            numRows,
            endVipRow,
            endStandardRow,
            endEconomicalRow
        );
    }
}
