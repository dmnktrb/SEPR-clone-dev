package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.MyTicketDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SearchMyTicketsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TicketDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Ticket;
import at.ac.tuwien.sepr.groupphase.backend.repository.TicketRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TicketService;
import at.ac.tuwien.sepr.groupphase.backend.type.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TicketServiceImpl implements TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TicketRepository ticketRepository;

    @Autowired
    public TicketServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public  List<MyTicketDto> getTicketsOfUserByNameAndCategory(SearchMyTicketsDto searchForEventsDto) {

        System.out.println("Service");

        List<Long> orderIdsOfUser = null;
        PaymentStatus status = null;
        if (!("ALL".equalsIgnoreCase(searchForEventsDto.category().trim()))) {
            status = mapStringToPaymentStatus(searchForEventsDto.category());
        }


        if ("ALL".equalsIgnoreCase(searchForEventsDto.category().trim())) {
            System.out.println("I want to have all");
            orderIdsOfUser = this.ticketRepository.findOrderIdsByUserEmail(searchForEventsDto.email());
            System.out.println(orderIdsOfUser);
        } else if (searchForEventsDto.input().isEmpty()) {
            System.out.println("empty");
            orderIdsOfUser = this.ticketRepository.findOrderIdsByUserEmailAndTicketStatus(
                searchForEventsDto.email(), status);
            System.out.println(orderIdsOfUser);
        } else {
            System.out.println("nonEmpty");
            orderIdsOfUser = this.ticketRepository.findOrderIdsByUserEmailCategoryAndEventTitle(
                searchForEventsDto.email(), status, searchForEventsDto.input());
            System.out.println(orderIdsOfUser);
        }

        List<MyTicketDto> listOfMyTicketDtos = new ArrayList<>();

        for (Long id : orderIdsOfUser) {
            List<TicketDto> order = this.ticketRepository.findTicketDtosByOrderId(id);
            LocalDateTime date = this.ticketRepository.findPerformanceDateByTicketId(order.get(0).id());
            BigDecimal totalPrice = this.ticketRepository.findTotalPriceByOrderId(id);
            String eventName = this.ticketRepository.findEventNameByTicketId(order.get(0).id());
            if(searchForEventsDto.category().equals("ALL")) {
                status = this.ticketRepository.getPaymentStatusOfTicketWithId(order.get(0).id());
            }
            listOfMyTicketDtos.add(new MyTicketDto(id, order, totalPrice, eventName, status, date));
        }

        return listOfMyTicketDtos;
    }

    private PaymentStatus mapStringToPaymentStatus(String statusString) {
        if (statusString == null || statusString.isBlank()) {
            return null;
        }

        try {
            return PaymentStatus.valueOf(statusString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Ungültiger PaymentStatus: " + statusString, e);
        }
    }
}
