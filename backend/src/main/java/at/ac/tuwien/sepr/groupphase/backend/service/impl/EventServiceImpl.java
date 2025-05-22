package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.BasicEventInfoDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewEventDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateNewPerformanceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchForEventsDto;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSalesProjection;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapperImplemenation;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventResponseDto;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.EventValidator;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final EventValidator eventValidator;


    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository, EventMapperImplemenation eventMapperImpl, EventMapper eventMapper, PerformanceMapper performanceMapper, EventValidator eventValidator) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
        this.mapperImplemenation = eventMapperImpl;
        this.performanceMapper = performanceMapper;
        this.eventValidator = eventValidator;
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
    public EventTop10Dto getTop10EventsByMonth(String month, String category) {
        String normalizedMonth = normalizeMonth(month);

        List<EventSalesProjection> events = eventRepository
            .findTop10ByMonthAndOptionalCategory(normalizedMonth, category);

        return mapperImplemenation.eventEntityToEventTop10Dto(events, normalizedMonth);
    }


    @Transactional
    public List<BasicEventInfoDto> getAllFutureEvents() {
        LOGGER.info("Getting all future events");
        return eventRepository.findByStartDateGreaterThan(LocalDate.now()).stream()
            .map(event -> new BasicEventInfoDto(
                event.getName(),
                event.getDescription(),
                event.getId()
            ))
            .toList();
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

        Category category;
        switch (searchForEventsDto.type()) {
            case "Concert":
                category = Category.CONCERT;
                break;
            case "Theater":
                category = Category.THEATER;
                break;
            case "Opera":
                category = Category.OPERA;
                break;
            case "Festival":
                category = Category.FESTIVAL;
                break;
            case null, default:
                category = null;
        }


        List<Event> result = eventRepository.findByAttributes(minDuration, maxDuration, name, content, category);

        return result.stream()
            .map(eventMapper::eventToEventResponseDto)
            .toList();
    }

    /**
     * Create a new event.
     *
     * @param eventDto event dto containing information for creation
     * @throws ValidationException if a value is invalid
     * @throws IllegalArgumentException if a value is invalid
     * @throws NotFoundException if a given entity with id is not found
     */
    @Override
    public void create(CreateNewEventDto eventDto) throws ValidationException, IllegalArgumentException, NotFoundException {
        LOGGER.trace("create({})", eventDto);
        LOGGER.info("eventDto {}", eventDto);
        if (eventRepository.existsByName(eventDto.name())) {
            throw new IllegalArgumentException("Event already exists with the name " + eventDto.name());
        }
        eventValidator.validateForCreation(eventDto);

        LocalDate calculatedStart = eventDto.performances().stream()
            .map(p -> p.startDate().toLocalDate())
            .min(LocalDate::compareTo)
            .orElseThrow(() -> new IllegalArgumentException("No performances provided"));

        LocalDate calculatedEnd = eventDto.performances().stream()
            .map(p -> p.endDate().toLocalDate())
            .max(LocalDate::compareTo)
            .orElseThrow(() -> new IllegalArgumentException("No performances provided"));
        Event event = eventMapper.createNewEventDtoToEvent(eventDto);
        event.setStartDate(calculatedStart);
        event.setEndDate(calculatedEnd);

        // First save the event to get an ID
        Event savedEvent = eventRepository.save(event);

        // Create and save performances
        List<Performance> performances = new ArrayList<>();
        for (CreateNewPerformanceDto performanceDto : eventDto.performances()) {
            Performance performance = performanceMapper.createNewPerformanceDtoToPerformance(performanceDto);
            performance.setEvent(savedEvent);  // Set the saved event
            performances.add(performance);
        }
        savedEvent.setPerformances(performances);

        // Save again with performances
        Event finalSavedEvent = eventRepository.save(savedEvent);
    }

    @Override
    public EventResponseDto getEventByPerformanceId(Long performanceId) {
        LOGGER.info("Fetching event for performance ID: {}", performanceId);

        Event event = this.eventRepository.findByPerformanceId(performanceId);

        return eventMapper.eventToEventResponseDto(event);
    }

    @Override
    public EventResponseDto getEventInfoDtoById(Long eventId) {
        LOGGER.info("Fetching EventInfoDto for event ID: {}", eventId);

        Event event = this.eventRepository.findByEventId(eventId);

        return eventMapper.eventToEventResponseDto(event);
    }



    @Transactional
    public List<EventResponseDto> findAllFutureEventsBasedOnArtist(Long artistId) {
        LOGGER.info("findAllFutureEventsBasedOnArtist({})", artistId);
        List<Event> events = eventRepository.findAllFutureEventsBasedOnArtist(LocalDate.now(), artistId);
        return events.stream()
            .map(eventMapper::eventToEventResponseDto)
            .collect(Collectors.toList());
    }



}

