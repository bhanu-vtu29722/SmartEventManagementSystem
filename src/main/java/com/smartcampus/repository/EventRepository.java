package com.smartcampus.repository;

import com.smartcampus.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByDepartment(String department);
    List<Event> findByEventType(String eventType);
    
    @Query("SELECT COUNT(e) FROM Event e")
    long getTotalEventsCount();
}
