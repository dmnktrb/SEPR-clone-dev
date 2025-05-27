package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeatMapper {

    @Mapping(target = "rowNr", source = "seat.rowNr")
    @Mapping(target = "colNr", source = "seat.colNr")
    @Mapping(target = "status", source = "paymentStatus")
    SeatInfoDto ticketToSeatInfoDto(Ticket ticket);
}

