package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;

import java.util.List;

public interface TicketService {

    List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto);
}
