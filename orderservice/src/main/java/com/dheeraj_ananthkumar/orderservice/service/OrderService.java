package com.dheeraj_ananthkumar.orderservice.service;

import com.dheeraj_ananthkumar.orderservice.client.InventoryServiceClient;
import com.dheeraj_ananthkumar.orderservice.entity.Order;
import com.dheeraj_ananthkumar.orderservice.repository.OrderRepository;
import com.example.dheeraj_ananthkumar.bookingservice.event.BookingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final InventoryServiceClient inventoryServiceClient;

    @KafkaListener(topics="booking", groupId = "order-service")
    public void orderEvent(BookingEvent bookingEvent){
        log.info("Received order event: {}", bookingEvent);

        // create order object for the DB
        Order order = createOrder(bookingEvent);
        orderRepository.saveAndFlush(order);

        // update the inventory
        inventoryServiceClient.updateInventory(order.getEventId(), order.getTicketCount());
        log.info("Inventory updated for event {}, less tickets: {}", order.getEventId(), order.getTicketCount());
    }

    private Order createOrder(BookingEvent bookingEvent){
        return Order.builder()
                .customerId(bookingEvent.getUserId())
                .eventId(bookingEvent.getEventId())
                .ticketCount(bookingEvent.getTicketCount())
                .totalPrice(bookingEvent.getTotalPrice())
                .build();
    }
}
