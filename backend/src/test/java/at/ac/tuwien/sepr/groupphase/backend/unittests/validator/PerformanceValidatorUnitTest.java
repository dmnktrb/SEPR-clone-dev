package at.ac.tuwien.sepr.groupphase.backend.unittests.validator;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.service.validators.PerformanceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class PerformanceValidatorUnitTest {
    private PerformanceValidator validator;
    private Performance validPerformance;

    @Autowired
    public PerformanceValidatorUnitTest(PerformanceValidator validator) {
        this.validator = validator;
    }
}
