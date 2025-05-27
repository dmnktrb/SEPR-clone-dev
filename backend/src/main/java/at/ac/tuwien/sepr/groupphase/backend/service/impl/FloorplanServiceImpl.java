package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.FloorplanListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.FloorplanMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Floorplan;
import at.ac.tuwien.sepr.groupphase.backend.repository.FloorplanRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.FloorplanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FloorplanServiceImpl implements FloorplanService {
    private final FloorplanRepository floorplanRepository;
    private final FloorplanMapper floorplanMapper;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    public FloorplanServiceImpl(FloorplanRepository floorplanRepository, FloorplanMapper floorplanMapper) {
        this.floorplanRepository = floorplanRepository;
        this.floorplanMapper = floorplanMapper;
    }

    @Override
    public List<FloorplanListDto> findAll() {
        LOGGER.trace("Floorplans findAll()");
        return floorplanRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream().map(floorplanMapper::floorplanToListDto).collect(Collectors.toList());
    }
}
