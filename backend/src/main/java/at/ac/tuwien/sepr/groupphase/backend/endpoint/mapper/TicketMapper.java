package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TicketMapper {


    default PurchaseTicketResponseDto uuidsToPurchaseTicketResponseDto(List<UUID> uuidList) {
        return new PurchaseTicketResponseDto(uuidList);
    }
}
