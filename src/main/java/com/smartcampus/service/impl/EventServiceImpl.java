package com.smartcampus.service.impl;

import com.smartcampus.entity.Event;
import com.smartcampus.repository.EventRepository;
import com.smartcampus.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElseThrow(() -> new RuntimeException("Event not found"));
    }

    @Override
    public Event saveEvent(Event event) {
        if(event.getAvailableSeats() == null) {
            event.setAvailableSeats(event.getCapacity());
        }
        return eventRepository.save(event);
    }

    @Override
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    @Override
    public List<Event> searchEvents(String keyword) {
        // Implement simple search if necessary. We could use Specification for complex search.
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getEventsByDepartment(String department) {
        return eventRepository.findByDepartment(department);
    }

    @Override
    public long getTotalEvents() {
        return eventRepository.getTotalEventsCount();
    }
}
