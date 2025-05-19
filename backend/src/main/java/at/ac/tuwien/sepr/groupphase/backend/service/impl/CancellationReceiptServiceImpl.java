package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.repository.CancellationReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.CancellationReceiptService;
import at.ac.tuwien.sepr.groupphase.backend.service.ReceiptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CancellationReceiptServiceImpl implements CancellationReceiptService {

    private final CancellationReceiptRepository receiptCancellationRepository;
    private final ReceiptRepository receiptRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public CancellationReceiptServiceImpl(CancellationReceiptRepository receiptCancellationRepository, ReceiptRepository receiptRepository) {
        this.receiptCancellationRepository = receiptCancellationRepository;
        this.receiptRepository = receiptRepository;
    }

    @Transactional
    public InvoiceCancellationDto fetchCreateInvoiceCancellationByOrderId(Long orderId) {

        CancellationReceipt cancellationReceipt = new CancellationReceipt();
        Receipt receipt = this.receiptCancellationRepository.getReceiptWithOrderId(orderId);
        cancellationReceipt.setReceipt(receipt);
        cancellationReceipt.setInvoiceCancellationDate(LocalDateTime.now());
        this.receiptCancellationRepository.save(cancellationReceipt);

        System.out.println("help1");
        List<TicketDto> orders = this.receiptRepository.findTicketDtosByOrderId(orderId);
        InvoiceProjection invoice = this.receiptRepository.findInvoiceByOrderId(orderId);

        Long invoiceCancellationId = this.receiptCancellationRepository.findInvoiceCancellationIdByReceiptId(invoice.getInvoiceId());
        LocalDateTime cancellationReceiptDate = this.receiptCancellationRepository.findLatestCancellationDateByReceiptId(receipt.getId());

        return new InvoiceCancellationDto(
            invoiceCancellationId,

            invoice.getInvoiceId(),

            invoice.getOrderId(),
            invoice.getCustomerId(),
            invoice.getCustomerName(),
            invoice.getCustomerEmail(),
            invoice.getCustomerCountry(),
            invoice.getCustomerStreet(),
            invoice.getCustomerHouseNumber(),
            invoice.getCustomerCity(),
            invoice.getEventName(),
            invoice.getVenueEvent(),
            invoice.getPerformanceDate(),
            invoice.getInvoiceDate(),
            cancellationReceiptDate,
            invoice.getOrderDate(),
            invoice.getTotalPrice(),
            orders,
            invoice.getPaymentStatusEnum()
        );
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanupOldReceiptsAndCancellations() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusYears(3);

        receiptRepository.deleteReceiptsOlderThanWithoutCancellation(cutoffDate);

        List<Long> receiptIdsToDelete = receiptRepository.findReceiptIdsWithLatestCancellationOlderThan(cutoffDate);

        if (!receiptIdsToDelete.isEmpty()) {
            receiptCancellationRepository.deleteCancellationReceiptsByReceiptIds(receiptIdsToDelete);
            receiptRepository.deleteReceiptsByIds(receiptIdsToDelete);
        }

        receiptCancellationRepository.deleteOldCancellationReceiptsExceptLatest(cutoffDate);
    }
}
