package at.ac.tuwien.sepr.groupphase.backend.service.impl;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MinimalEventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapperImplemenation;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;

import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation for handling event-related operations.
 * Specifically, this class contains logic to retrieve events associated with a given artist.
 */

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final EventMapperImplemenation mapperImplemenation;
    private final PerformanceMapper performanceMapper;
    private final PerformanceRepository performanceRepo;


    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository, EventMapperImplemenation eventMapperImpl, EventMapper eventMapper, PerformanceMapper performanceMapper, PerformanceRepository performanceRepo) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
        this.mapperImplemenation = eventMapperImpl;
        this.performanceMapper = performanceMapper;
        this.performanceRepo = performanceRepo;
    }

    /**
     * Converts a full English month name to its corresponding two-digit numerical string.
     *
     * @param month the name of the month (case-insensitive, e.g., "January")
     * @return a two-digit month string (e.g., "01") or the original input if not matched
     */
    public static String normalizeMonth(String month) {
        if (month == null) {
            return null;
        }

        switch (month.toUpperCase()) {
            case "JANUARY":
                return "01";
            case "FEBRUARY":
                return "02";
            case "MARCH":
                return "03";
            case "APRIL":
                return "04";
            case "MAY":
                return "05";
            case "JUNE":
                return "06";
            case "JULY":
                return "07";
            case "AUGUST":
                return "08";
            case "SEPTEMBER":
                return "09";
            case "OCTOBER":
                return "10";
            case "NOVEMBER":
                return "11";
            case "DECEMBER":
                return "12";
            default:
                return month;
        }
    }


    /**
     * Retrieves top 10 events across different categories for a given month.
     *
     * @param month the month for which to retrieve top events.
     * @return a list of {@link EventTop10Dto} objects, including all events, concerts, theater, opera, and festivals
     */
    public List<EventTop10Dto> getTop10EventsByMonth(String month) {
        String normalizedMonth = normalizeMonth(month);

        List<EventTop10Dto> finalList = new ArrayList<>();

        List<Event> allEvents = eventRepository.findTop10ByMonthOrderBySalesDesc(normalizedMonth);
        EventTop10Dto allEventsMapped = mapperImplemenation.eventEntityToEventTop10Dto(allEvents, normalizedMonth);
        finalList.add(allEventsMapped);

        List<Event> concertEvents = eventRepository.findTop10ByMonthAndCategoryConcertOrderBySalesDesc(normalizedMonth);
        EventTop10Dto concertEventsMapped = mapperImplemenation.eventEntityToEventTop10Dto(concertEvents, normalizedMonth);
        finalList.add(concertEventsMapped);

        List<Event> theaterEvents = eventRepository.findTop10ByMonthAndCategoryTheaterOrderBySalesDesc(normalizedMonth);
        EventTop10Dto theaterEventsMapped = mapperImplemenation.eventEntityToEventTop10Dto(theaterEvents, normalizedMonth);
        finalList.add(theaterEventsMapped);

        List<Event> operaEvents = eventRepository.findTop10ByMonthAndCategoryOperaOrderBySalesDesc(normalizedMonth);
        EventTop10Dto operaEventsMapped = mapperImplemenation.eventEntityToEventTop10Dto(operaEvents, normalizedMonth);
        finalList.add(operaEventsMapped);

        List<Event> festivalEvents = eventRepository.findTop10ByMonthAndCategoryFestivalOrderBySalesDesc(normalizedMonth);
        EventTop10Dto festivalEventsMapped = mapperImplemenation.eventEntityToEventTop10Dto(festivalEvents, normalizedMonth);
        finalList.add(festivalEventsMapped);

        return finalList;
    }


    /**
     * Retrieves all events associated with a specific artist ID.
     * Converts each Event entity into a simplified DTO for API responses.
     *
     * @param id the ID of the artist
     * @return list of event response DTOs related to the given artist
     */
    @Override
    public List<EventResponseDto> getEventsOfOneArtist(Long id) {
        LOGGER.info("Getting events of one artist with id {}", id);
        List<Event> matchingEvents = this.eventRepository.findByArtists_Id(id);
        return matchingEvents.stream().map(event -> {
            EventResponseDto dto = new EventResponseDto();
            dto.setId(event.getId());
            dto.setTitle(event.getName());
            dto.setStageName(event.getStageName());
            dto.setBeginDate(event.getStartDate().toString());
            dto.setEndDate(event.getEndDate().toString());
            return dto;
        }).toList();
    }

    @Override
    public List<EventResponseDto> filterForEvents(SearchForEventsDto searchForEventsDto) {
        String name;
        if (searchForEventsDto.name() != null) {
            name = searchForEventsDto.name();
        } else {
            name = null;
        }

        String content;
        if (searchForEventsDto.content() != null) {
            content = searchForEventsDto.content();
        } else {
            content = null;
        }

        Integer minDuration;
        Integer maxDuration;
        if (searchForEventsDto.duration() != null) {
            minDuration = searchForEventsDto.duration() - 30;
            maxDuration = searchForEventsDto.duration() + 30;
        } else {
            minDuration = null;
            maxDuration = null;
        }
        LOGGER.info("Search parameters: name: " + name + ", content: " + content + ", minDuration: " + minDuration + ", maxDuration: " + maxDuration);

        List<Event> result = eventRepository.findByAttributes(minDuration, maxDuration, name, content);

        return result.stream()
            .map(eventMapper::eventToEventResponseDto)
            .toList();
    }

    /**
     * Create a new event.
     *
     * @param eventDto event dto containing information for creation
     * @throws ValidationException if a value is invalid
     */
    @Override
    public void create(CreateNewEventDto eventDto) throws ValidationException {
        LOGGER.trace("create({})", eventDto);
        LOGGER.info("eventDto {}", eventDto);
        Event event = eventMapper.createNewEventDtoToEvent(eventDto);

        // First save the event to get an ID
        Event savedEvent = eventRepository.save(event);

        // Create and save performances
        if (eventDto.performances() != null) {
            List<Performance> performances = new ArrayList<>();
            for (CreateNewPerformanceDto performanceDto : eventDto.performances()) {
                Performance performance = performanceMapper.createNewPerformanceDtoToPerformance(performanceDto);
                performance.setEvent(savedEvent);  // Set the saved event
                performances.add(performance);
            }
            savedEvent.setPerformances(performances);
        }

        // Save again with performances
        Event finalSavedEvent = eventRepository.save(savedEvent);
    }
}

