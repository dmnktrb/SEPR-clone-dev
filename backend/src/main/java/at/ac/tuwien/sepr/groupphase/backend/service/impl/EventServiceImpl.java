package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.EventService;
import at.ac.tuwien.sepr.groupphase.backend.type.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.List;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllFutureEvents() {

        if (eventRepository.count() == 0) {
            Event event1 = Event.EventBuilder.anEvent()
                .withName("Vienna Philharmonic Concert")
                .withArtist("Vienna Philharmonic")
                .withCategory(Category.CONCERT)
                .withDescription("An evening of classical music at the Musikverein.")
                .withDate(LocalDate.now().minusDays(30))
                .withDuration(120)
                .build();

            Event event2 = Event.EventBuilder.anEvent()
                .withName("Techno Night")
                .withArtist("DJ Neon")
                .withCategory(Category.OPERA)
                .withDescription("A night of electronic beats and dance.")
                .withDate(LocalDate.now().plusDays(30))
                .withDuration(90)
                .build();

            eventRepository.save(event1);
            eventRepository.save(event2);
            System.out.println("SAVING NEW EVENTS!!!!!!");
        }
        System.out.println(eventRepository.findAll());

        return eventRepository.findByDateGreaterThanEqual(LocalDate.now());
    }
}
