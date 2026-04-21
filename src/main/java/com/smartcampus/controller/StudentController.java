package com.smartcampus.controller;

import com.smartcampus.entity.Event;
import com.smartcampus.entity.Feedback;
import com.smartcampus.entity.Student;
import com.smartcampus.service.EventService;
import com.smartcampus.service.FeedbackService;
import com.smartcampus.service.RegistrationService;
import com.smartcampus.service.StudentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private EventService eventService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private FeedbackService feedbackService;

    // --- Authentication Flow ---

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("student", new Student());
        return "student-signup";
    }

    @PostMapping("/signup")
    public String processSignup(@Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult, Model model, RedirectAttributes rt) {
        if (bindingResult.hasErrors()) {
            return "student-signup";
        }
        try {
            studentService.registerStudent(student);
            rt.addFlashAttribute("successMessage", "Account created successfully! Please sign in.");
            return "redirect:/student/signin";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "student-signup";
        }
    }

    @GetMapping("/signin")
    public String showSigninForm() {
        return "student-login";
    }

    @PostMapping("/signin")
    public String processSignin(@RequestParam String email, @RequestParam String password,
                                HttpSession session, RedirectAttributes rt) {
        try {
            Student student = studentService.authenticateStudent(email, password);
            session.setAttribute("loggedInEmail", student.getEmail());
            session.setAttribute("loggedInName", student.getName());
            return "redirect:/student/dashboard";
        } catch (RuntimeException e) {
            rt.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/student/signin";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes rt) {
        session.invalidate();
        rt.addFlashAttribute("successMessage", "You have been logged out.");
        return "redirect:/";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, 
                                        @RequestParam String department, 
                                        @RequestParam Integer year, 
                                        @RequestParam String newPassword, 
                                        RedirectAttributes rt, Model model) {
        try {
            studentService.resetPassword(email, department, year, newPassword);
            rt.addFlashAttribute("successMessage", "Password has been successfully changed! Please sign in.");
            return "redirect:/student/signin";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "forgot-password";
        }
    }

    // --- Secured Flow ---

    private Student getLoggedInStudent(HttpSession session) {
        String email = (String) session.getAttribute("loggedInEmail");
        if (email == null) return null;
        return studentService.getStudentByEmail(email).orElse(null);
    }

    @GetMapping("/dashboard")
    public String showStudentDashboard(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/student/signin";
        }
        model.addAttribute("student", student);
        model.addAttribute("registrations", registrationService.getRegistrationsForStudent(student));
        return "registered-events";
    }

    @GetMapping("/register/{eventId}")
    public String showRegistrationConfirmation(@PathVariable Long eventId, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/student/signin";
        }
        Event event = eventService.getEventById(eventId);
        model.addAttribute("event", event);
        model.addAttribute("student", student);
        return "register";
    }

    @PostMapping("/register/{eventId}")
    public String mapProcess1ClickRegistration(@PathVariable Long eventId, HttpSession session, RedirectAttributes rt) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/student/signin";
        }
        Event event = eventService.getEventById(eventId);
        try {
            registrationService.registerStudentForEvent(student, event);
            rt.addFlashAttribute("successMessage", "Registration Successful for " + event.getTitle() + "!");
            return "redirect:/student/dashboard";
        } catch (RuntimeException e) {
            rt.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/student/dashboard";
        }
    }
    
    @GetMapping("/feedback/{eventId}")
    public String showFeedbackForm(@PathVariable Long eventId, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/student/signin";
        
        Event event = eventService.getEventById(eventId);
        model.addAttribute("event", event);
        model.addAttribute("student", student);
        model.addAttribute("feedback", new Feedback());
        return "feedback";
    }

    @PostMapping("/feedback/{eventId}")
    public String processFeedback(@PathVariable Long eventId, 
                                  @Valid @ModelAttribute("feedback") Feedback feedback,
                                  BindingResult bindingResult, HttpSession session, Model model, RedirectAttributes rt) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/student/signin";
        Event event = eventService.getEventById(eventId);
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", event);
            model.addAttribute("student", student);
            return "feedback";
        }
        try {
            feedbackService.saveFeedback(student, event, feedback);
            rt.addFlashAttribute("successMessage", "Feedback submitted successfully.");
            return "redirect:/student/dashboard";
        } catch(RuntimeException e) {
            model.addAttribute("event", event);
            model.addAttribute("student", student);
            model.addAttribute("errorMessage", e.getMessage());
            return "feedback";
        }
    }

    @PostMapping("/cancel/{registrationId}")
    public String cancelRegistration(@PathVariable Long registrationId, HttpSession session, RedirectAttributes rt) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/student/signin";
        try {
            registrationService.cancelRegistration(registrationId, student.getEmail());
            rt.addFlashAttribute("successMessage", "Registration cancelled successfully. Your seat has been released.");
        } catch (RuntimeException e) {
            rt.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/student/dashboard";
    }
}
