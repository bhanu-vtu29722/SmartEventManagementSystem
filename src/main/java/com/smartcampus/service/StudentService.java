package com.smartcampus.service;

import com.smartcampus.entity.Student;
import com.smartcampus.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;

    public Student registerStudent(Student student) {
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered. Please sign in.");
        }
        return studentRepository.save(student);
    }

    public Student authenticateStudent(String email, String password) {
        Optional<Student> opt = studentRepository.findByEmail(email);
        if (opt.isPresent() && opt.get().getPassword().equals(password)) {
            return opt.get();
        }
        throw new RuntimeException("Invalid email or password");
    }
    
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public void resetPassword(String email, String department, Integer year, String newPassword) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email."));
        
        if (!student.getDepartment().equalsIgnoreCase(department) || !student.getYear().equals(year)) {
            throw new RuntimeException("Security Verification failed! Department or Year of Study is incorrect.");
        }
        
        student.setPassword(newPassword);
        studentRepository.save(student);
    }
}
