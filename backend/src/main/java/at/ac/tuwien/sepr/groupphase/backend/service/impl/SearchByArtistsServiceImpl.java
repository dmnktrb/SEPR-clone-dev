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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Service implementation for searching artists based on name fields (first name, last name, artist name).
 */
@Service
public class SearchByArtistsServiceImpl implements SearchByArtistService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SearchByArtistValidator searchByArtistValidator;
    private final ArtistRepository artistRepository;

    public SearchByArtistsServiceImpl(SearchByArtistValidator searchByArtistValidator, ArtistRepository artistRepository) {
        this.searchByArtistValidator = searchByArtistValidator;
        this.artistRepository = artistRepository;
    }


    /**
     * Service implementation for searching artists based on name fields (first name, last name, artist name).
     */
    @Override
    public List<SearchByArtistDto> getAllMatchingArtists(SearchByArtistDto searchByArtistDto) throws ValidationException {
        LOGGER.info("Getting matching artists");

        this.searchByArtistValidator.validateSearchForEventsByArtists(searchByArtistDto);

        List<Artist> artists = new ArrayList<>();

        if (!isBlank(searchByArtistDto.firstname())) {
            LOGGER.info("Searching by first name");
            artists.addAll(this.artistRepository.findByFirstNameContainingIgnoreCase(searchByArtistDto.firstname()));
        }

        if (!isBlank(searchByArtistDto.lastname())) {
            LOGGER.info("Searching by last name");
            artists.addAll(this.artistRepository.findByLastNameContainingIgnoreCase(searchByArtistDto.lastname()));
        }

        if (!isBlank(searchByArtistDto.artistname())) {
            LOGGER.info("Searching by artist name");
            artists.addAll(this.artistRepository.findByArtistNameContainingIgnoreCase(searchByArtistDto.artistname()));
        }
        return artists.stream()
            .distinct()
            .map(artist -> new SearchByArtistDto(
                artist.getId(),
                artist.getFirstName(),
                artist.getLastName(),
                artist.getArtistName()
            ))
            .toList();
    }

    /**
     * Checks if a string is null or blank (only whitespace).
     *
     * @param s the input string
     * @return true if the string is null or blank, false otherwise
     */
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
