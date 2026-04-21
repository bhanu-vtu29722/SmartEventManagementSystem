package com.smartcampus.repository;

import com.smartcampus.entity.Event;
import com.smartcampus.entity.Feedback;
import com.smartcampus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByEvent(Event event);
    boolean existsByStudentAndEvent(Student student, Event event);
}
