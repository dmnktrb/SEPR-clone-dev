package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRowRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.SeatRowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;

@Service
public class SeatRowServiceImpl implements SeatRowService {
    private final SeatRowRepository seatRowRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public SeatRowServiceImpl(SeatRowRepository seatRowRepository) {
        this.seatRowRepository = seatRowRepository;
    }
}
