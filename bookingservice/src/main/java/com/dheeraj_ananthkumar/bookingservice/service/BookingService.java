package com.dheeraj_ananthkumar.bookingservice.service;

import com.dheeraj_ananthkumar.bookingservice.client.InventoryServiceClient;
import com.dheeraj_ananthkumar.bookingservice.entity.Customer;
import com.dheeraj_ananthkumar.bookingservice.event.BookingEvent;
import com.dheeraj_ananthkumar.bookingservice.repository.CustomerRepository;
import com.dheeraj_ananthkumar.bookingservice.request.BookingRequest;
import com.dheeraj_ananthkumar.bookingservice.response.BookingResponse;
import com.dheeraj_ananthkumar.bookingservice.response.InventoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    private final CustomerRepository customerRepository;
    private final InventoryServiceClient inventoryServiceClient;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;
    public BookingResponse createBooking(final BookingRequest request) {
        // check if customer exists
        final Customer customer = customerRepository.findById(request.getUserId()).orElse(null);
        if(customer == null){
            throw new RuntimeException("User not found");
        }
        // checking if we are getting inventory data
        final InventoryResponse inventoryResponse = inventoryServiceClient.getInventory(request.getEventId());
        log.info("Inventory service response: {}", inventoryResponse);
        if(inventoryResponse.getCapacity() < request.getTicketCount()){
            throw new RuntimeException("Not enough inventory");
        }

        // create booking, will be an event that is put on a kafka topic
        final BookingEvent bookingEvent = createBookingEvent(request, customer, inventoryResponse);

        // sending booking to order service on a kafka topic
        kafkaTemplate.send("booking", bookingEvent);
        log.info("Booking sent to kafka: {}", bookingEvent);
        return BookingResponse.builder()
                .userId(bookingEvent.getUserId())
                .eventId(bookingEvent.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build();
    }
    private BookingEvent createBookingEvent(final BookingRequest request, final Customer customer,
                                            final InventoryResponse inventoryResponse){
        return BookingEvent.builder()
                .userId(customer.getId())
                .eventId(request.getEventId())
                .ticketCount(request.getTicketCount())
                .totalPrice(inventoryResponse.getTicketPrice().multiply(BigDecimal.valueOf(request.getTicketCount())))
                .build();
    }
}
