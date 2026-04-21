package com.smartcampus.service;

import com.smartcampus.entity.Event;
import com.smartcampus.entity.Feedback;
import com.smartcampus.entity.Student;
import com.smartcampus.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {
    
    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback saveFeedback(Student student, Event event, Feedback feedback) {
        if(feedbackRepository.existsByStudentAndEvent(student, event)) {
            throw new RuntimeException("You have already submitted feedback for this event.");
        }
        feedback.setStudent(student);
        feedback.setEvent(event);
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getFeedbackForEvent(Event event) {
        return feedbackRepository.findByEvent(event);
    }
}
