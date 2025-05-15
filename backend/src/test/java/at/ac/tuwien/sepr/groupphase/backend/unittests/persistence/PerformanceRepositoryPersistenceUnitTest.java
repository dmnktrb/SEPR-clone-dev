package at.ac.tuwien.sepr.groupphase.backend.unittests.persistence;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@ActiveProfiles({"test", "generateData"})
@Transactional
public class PerformanceRepositoryPersistenceUnitTest {
    @Autowired
    private PerformanceRepository repository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @BeforeAll
    static void setUpTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

<<<<<<< HEAD
    /*@Test
    public void filterWithDataOfExistingPerformanceReturnsMatchingPerformance() {
        List<Performance> res = repository.findPerformancesByFilters(
            LocalDate.parse("2025-05-13").atStartOfDay(),
            LocalDate.parse("2025-07-10").atStartOfDay(),
            10000L,
            8L,
            3L
        );
        assertAll(
            () -> assertThat(res).hasSize(0),
            () -> assertThat(res.get(0).getId()).isEqualTo(8L)
        );
    }*/
=======
    // @Test
    // public void filterWithDataOfExistingPerformanceReturnsMatchingPerformance() {
    //    List<Performance> res = repository.findPerformancesByFilters(
    //      LocalDate.parse("2025-05-13").atStartOfDay(),
    //      LocalDate.parse("2025-07-10").atStartOfDay(),
    //      10000L,
    //      8L,
    //      3L
    //  );
    //  assertAll(
    //      () -> assertThat(res).hasSize(1),
    //      () -> assertThat(res.get(0).getId()).isEqualTo(8L)
    //  );
    // }
>>>>>>> dev

    @Test
    public void findMinimalSeatPriceReturnsCorrectPrice() {
        long res = repository.findMinAvailableSeatPrice(1L);

        assertThat(res).isEqualTo(100L);
    }

    @Test
    public void findAllWhenPassingNoFilters() {
        List<Performance> performances = repository.findPerformancesByFilters(
            null,
            null,
            null,
            null,
            null
        );

        assertThat(performances).hasSize(200);
    }
}
