package com.dheeraj_ananthkumar.inventoryservice.service;

import com.dheeraj_ananthkumar.inventoryservice.entity.Event;
import com.dheeraj_ananthkumar.inventoryservice.entity.Venue;
import com.dheeraj_ananthkumar.inventoryservice.repository.EventRepository;
import com.dheeraj_ananthkumar.inventoryservice.repository.VenueRepository;
import com.dheeraj_ananthkumar.inventoryservice.response.EventInventoryResponse;
import com.dheeraj_ananthkumar.inventoryservice.response.VenueInventoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    public List<EventInventoryResponse> getAllEvents(){
       final List<Event> events = eventRepository.findAll();
       return events.stream().map(event -> EventInventoryResponse.builder()
               .event(event.getName())
               .capacity(event.getLeftCapacity())
               .venue(event.getVenue())
               .build()).collect(Collectors.toList());
    }

    public VenueInventoryResponse getVenueInformation(Long venueId) {
        final Venue venue = venueRepository.findById(venueId).orElse(null);
        return VenueInventoryResponse.builder().venueId(venue.getId())
                .venueName(venue.getName())
                .totalCapacity(venue.getTotalCapacity()).build();
    }

    public EventInventoryResponse getEventInventory(final Long eventId) {
        final Event event = eventRepository.findById(eventId).orElse(null);
        return EventInventoryResponse.builder()
                .event(event.getName())
                .capacity(event.getLeftCapacity())
                .venue(event.getVenue())
                .ticketPrice(event.getTicketPrice())
                .eventId(event.getId())
                .build();
    }

    public void updateEventCapacity(final Long eventId, final Long ticketsBooked) {
        final Event event = eventRepository.findById(eventId).orElse(null);
        event.setLeftCapacity(event.getLeftCapacity() - ticketsBooked);
        eventRepository.saveAndFlush(event);
        log.info("Updated event capacity for event id: {} with tickets booked: {}", eventId, ticketsBooked);
    }
}
