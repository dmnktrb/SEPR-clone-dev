package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FloorplanListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FloorplanMapper {

    FloorplanListDto floorplanToListDto(Floorplan floorplan);
}
