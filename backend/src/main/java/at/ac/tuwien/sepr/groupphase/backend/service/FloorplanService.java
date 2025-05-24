package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FloorplanListDto;

import java.util.List;

public interface FloorplanService {

    /**
     * Retrieves all floorplans ordered by the name.
     *
     * @return a list of all Floorplans ListDtos sorted by the name
     */
    List<FloorplanListDto> findAll();
}
