package com.smartcampus.repository;

import com.smartcampus.entity.Event;
import com.smartcampus.entity.Registration;
import com.smartcampus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByStudentAndEvent(Student student, Event event);
    List<Registration> findByStudent(Student student);
    List<Registration> findByEvent(Event event);
    
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = ?1")
    long countByEventId(Long eventId);

    @Query("SELECT COUNT(r) FROM Registration r")
    long getTotalRegistrationsCount();
    
    @Query("SELECT r.event, COUNT(r) as regCount FROM Registration r GROUP BY r.event ORDER BY regCount DESC")
    List<Object[]> findPopularEvents();
}
