package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceCancellationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceProjection;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.CancellationReceipt;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Receipt;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReceiptRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ReceiptService;
import at.ac.tuwien.sepr.groupphase.backend.type.OrderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReceiptServiceImpl implements ReceiptService {
    private final ReceiptRepository receiptRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    public ReceiptServiceImpl(ReceiptRepository receiptRepository) {
        this.receiptRepository = receiptRepository;
    }

    @Transactional
    public InvoiceDto fetchCreateInvoiceByOrderId(Long orderId) {

        Receipt receipt = new Receipt();
        ApplicationUser user = this.receiptRepository.findUserByOrderId(orderId);
        receipt.setUser(user);
        Order order = this.receiptRepository.getOrderByOrderId(orderId);
        receipt.setOrder(order);
        receipt.setOrderType(OrderType.TICKET);
        receipt.setReceiptDate(LocalDateTime.now());
        this.receiptRepository.save(receipt);



        List<TicketDto> orders = this.receiptRepository.findTicketDtosByOrderId(orderId);
        InvoiceProjection invoice = this.receiptRepository.findInvoiceByOrderId(orderId);

        return new InvoiceDto(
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
            invoice.getOrderDate(),
            invoice.getTotalPrice(),
            orders,
            invoice.getPaymentStatusEnum()
        );
    }


}
