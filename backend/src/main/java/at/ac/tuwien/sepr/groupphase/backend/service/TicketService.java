package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

/**
 * Service interface defining ticket-related business operations.
 */
public interface TicketService {

    /**
     * Retrieves a list of tickets for a user filtered by event name, category, and input.
     *
     * @param searchForEventsDto DTO containing search parameters such as user email, category, and input string
     * @return a list of {@link MyTicketDto} matching the search criteria
     * @throws ValidationException if the search parameters are invalid
     */
    List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto) throws ValidationException;
}
