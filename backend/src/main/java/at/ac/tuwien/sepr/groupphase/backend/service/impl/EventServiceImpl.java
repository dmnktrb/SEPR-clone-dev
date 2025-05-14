package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10AllCategoriesDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10Dto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventTop10SingleDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.EventMapperImplemenation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final EventMapperImplemenation mapperImplemenation;


    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository, EventMapper eventMapper, EventMapperImplemenation mapperImplemenation) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
        this.mapperImplemenation = mapperImplemenation;
    }

    /**
     * Converts a full English month name to its corresponding two-digit numerical string.
     *
     * @param month the name of the month (case-insensitive, e.g., "January")
     * @return a two-digit month string (e.g., "01") or the original input if not matched
     */
    public static String normalizeMonth(String month) {
        if (month == null) return null;

        switch (month.toUpperCase()) {
            case "JANUARY": return "01";
            case "FEBRUARY": return "02";
            case "MARCH": return "03";
            case "APRIL": return "04";
            case "MAY": return "05";
            case "JUNE": return "06";
            case "JULY": return "07";
            case "AUGUST": return "08";
            case "SEPTEMBER": return "09";
            case "OCTOBER": return "10";
            case "NOVEMBER": return "11";
            case "DECEMBER": return "12";
            default: return month;
        }
    }


    /**
     * Retrieves top 10 events across different categories for a given month.

     * @param month the month for which to retrieve top events.
     * @return a list of {@link EventTop10Dto} objects, including:
     *         all events, concerts, theater, opera, and festivals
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


}
