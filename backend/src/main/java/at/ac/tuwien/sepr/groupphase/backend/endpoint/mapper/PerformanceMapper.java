package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimplePerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface PerformanceMapper {
    @Mapping(target = "id", source = "performance.id")
    @Mapping(target = "date", source = "performance.date")
    @Mapping(target = "event", source = "minimalEventInfoDto")
    SimplePerformanceDto mapPerformanceToSimplePerformanceDto(Performance performance, MinimalEventInfoDto minimalEventInfoDto);

}
