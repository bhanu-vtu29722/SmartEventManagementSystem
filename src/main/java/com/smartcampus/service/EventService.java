package com.smartcampus.service;

import com.smartcampus.entity.Event;

import java.util.List;

public interface EventService {
    List<Event> getAllEvents();
    Event getEventById(Long id);
    Event saveEvent(Event event);
    void deleteEvent(Long id);
    List<Event> searchEvents(String keyword);
    List<Event> getEventsByDepartment(String department);
    long getTotalEvents();
}
