package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.FloorplanService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReceiptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/receipt")
public class ReceiptEndpoint {
    private final ReceiptService receiptService;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public ReceiptEndpoint(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }
}
