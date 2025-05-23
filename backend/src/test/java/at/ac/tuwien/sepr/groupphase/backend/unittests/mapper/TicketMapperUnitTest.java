
package at.ac.tuwien.sepr.groupphase.backend.unittests.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PurchaseTicketResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TicketMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TicketMapperUnitTest {

    private final TicketMapper mapper = new TicketMapper() { };

    @Test
    @DisplayName("Mapping a list of UUIDs produces a DTO containing exactly those UUIDs")
    public void testUuidsToDto_withPopulatedList() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        List<UUID> input = Arrays.asList(a, b);

        PurchaseTicketResponseDto dto = mapper.uuidsToPurchaseTicketResponseDto(input);

        assertNotNull(dto, "DTO should not be null");
        assertEquals(input, dto.uuids(), "DTO must contain the same UUID list");
    }

    @Test
    @DisplayName("Mapping an empty list produces a DTO with an empty list")
    public void testUuidsToDto_withEmptyList() {
        List<UUID> input = Collections.emptyList();

        PurchaseTicketResponseDto dto = mapper.uuidsToPurchaseTicketResponseDto(input);

        assertNotNull(dto, "DTO should not be null even for empty input");
        assertTrue(dto.uuids().isEmpty(), "DTO list should be empty");
    }

    @Test
    @DisplayName("Mapping null propagates null into the DTO")
    public void testUuidsToDto_withNullList() {
        PurchaseTicketResponseDto dto = mapper.uuidsToPurchaseTicketResponseDto(null);

        assertNotNull(dto, "DTO itself should not be null");
        assertNull(dto.uuids(), "DTO.getUuids() should be null when input was null");
    }
}

    @Test
    @DisplayName("Mapping an empty list produces a DTO with an empty list")
    public void testUuidsToDto_withEmptyList() {
        List<UUID> input = Collections.emptyList();

        PurchaseTicketResponseDto dto = mapper.uuidsToPurchaseTicketResponseDto(input);

        assertNotNull(dto, "DTO should not be null even for empty input");
        assertTrue(dto.uuids().isEmpty(), "DTO list should be empty");
    }

    @Test
    @DisplayName("Mapping null propagates null into the DTO")
    public void testUuidsToDto_withNullList() {
        PurchaseTicketResponseDto dto = mapper.uuidsToPurchaseTicketResponseDto(null);

        assertNotNull(dto, "DTO itself should not be null");
        assertNull(dto.uuids(), "DTO.getUuids() should be null when input was null");
    }
}