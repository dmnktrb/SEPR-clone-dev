package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;

@Component
public class PerformanceMapper {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final PerformanceRepository repository;

    @Autowired
    public PerformanceMapper(PerformanceRepository repository) {
        this.repository = repository;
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
}
