package com.smartcampus.service;

import com.smartcampus.entity.Event;
import com.smartcampus.entity.Registration;
import com.smartcampus.entity.Student;
import com.smartcampus.repository.EventRepository;
import com.smartcampus.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Transactional
    public Registration registerStudentForEvent(Student student, Event event) {
        if (registrationRepository.existsByStudentAndEvent(student, event)) {
            throw new RuntimeException("Student already registered for this event.");
        }
        
        if (event.getAvailableSeats() <= 0) {
            throw new RuntimeException("Event is full.");
        }

        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setEvent(event);
        registration.setRegistrationDate(LocalDateTime.now());

        return registrationRepository.save(registration);
    }
    
    public List<Registration> getRegistrationsForStudent(Student student) {
        return registrationRepository.findByStudent(student);
    }

    public long getTotalRegistrations() {
        return registrationRepository.getTotalRegistrationsCount();
    }
    
    public List<Object[]> getPopularEvents() {
        return registrationRepository.findPopularEvents();
    }

    @Transactional
    public void cancelRegistration(Long registrationId, String studentEmail) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (!registration.getStudent().getEmail().equals(studentEmail)) {
            throw new RuntimeException("Unauthorized to cancel this registration.");
        }

        Event event = registration.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + 1);
        eventRepository.save(event);

        registrationRepository.delete(registration);
    }
}
