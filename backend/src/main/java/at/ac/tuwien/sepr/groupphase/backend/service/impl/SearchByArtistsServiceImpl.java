package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchByArtistDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.SearchByArtistService;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.SearchByArtistValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;


@Service
public class SearchByArtistsServiceImpl implements SearchByArtistService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SearchByArtistValidator searchByArtistValidator;
    private final ArtistRepository artistRepository;

    public SearchByArtistsServiceImpl(SearchByArtistValidator searchByArtistValidator, ArtistRepository artistRepository) {
        this.searchByArtistValidator = searchByArtistValidator;
        this.artistRepository = artistRepository;
    }

    @Override
    public List<EventInfoDto> searchForEventsByArtist(SearchByArtistDto searchByArtistDto) throws ValidationException {
        LOGGER.info("Searching for events by artist");
        this.searchByArtistValidator.validateSearchForEventsByArtists(searchByArtistDto);

        List<Artist> artists = new java.util.ArrayList<>(List.of());

        if (!Objects.equals(searchByArtistDto.artistFirstName(), "") && searchByArtistDto.artistFirstName() != null) {
            LOGGER.info("Searching for events by artist firstName");
            artists.addAll(this.artistRepository.findByFirstNameContainingIgnoreCase(searchByArtistDto.artistFirstName()));
        }
        if (!Objects.equals(searchByArtistDto.artistSecondName(), "") && searchByArtistDto.artistSecondName() != null) {
            LOGGER.info("Searching for events by artist lastName");
            artists.addAll(this.artistRepository.findByLastNameContainingIgnoreCase(searchByArtistDto.artistSecondName()));
        }
        if (!Objects.equals(searchByArtistDto.stageName(), "") && searchByArtistDto.stageName() != null) {
            LOGGER.info("Searching for events by artist bandName");
            artists.addAll(this.artistRepository.findByStageNameContainingIgnoreCase(searchByArtistDto.stageName()));
        }
        if (!Objects.equals(searchByArtistDto.bandName(), "") && searchByArtistDto.bandName() != null) {
            LOGGER.info("Searching for events by artist stageName");
            artists.addAll(this.artistRepository.findByBandNameContainingIgnoreCase(searchByArtistDto.bandName()));
        }

        LOGGER.info("Collecting search results in List of DTOs");
        return artists.stream()
            .flatMap(artist -> artist.getEvents().stream())
            .filter(event -> !event.getDate().isBefore(LocalDate.now()))
            .distinct()
            .map(event -> new EventInfoDto(

                event.getName(),
                event.getDescription(),
                event.getDate(),
                event.getDuration(),
                event.getArtists(),
                event.getId(),
                event.getPerformances()
            ))
            .toList();
    }

}
