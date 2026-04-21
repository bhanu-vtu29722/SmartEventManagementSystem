package com.smartcampus.controller;

import com.smartcampus.entity.Event;
import com.smartcampus.service.EventService;
import com.smartcampus.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private EventService eventService;
    
    @Autowired
    private RegistrationService registrationService;

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        return "admin/dashboard";
    }

    @GetMapping("/events/add")
    public String showAddEventForm(Model model) {
        model.addAttribute("event", new Event());
        return "admin/add-edit-event";
    }

    @PostMapping("/events/save")
    public String saveEvent(@Valid @ModelAttribute("event") Event event, BindingResult bindingResult, RedirectAttributes rt) {
        if (bindingResult.hasErrors()) {
            return "admin/add-edit-event";
        }
        eventService.saveEvent(event);
        rt.addFlashAttribute("successMessage", "Event saved successfully!");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/edit/{id}")
    public String showEditEventForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.getEventById(id));
        return "admin/add-edit-event";
    }

    @GetMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes rt) {
        eventService.deleteEvent(id);
        rt.addFlashAttribute("successMessage", "Event deleted successfully!");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("totalEvents", eventService.getTotalEvents());
        model.addAttribute("totalRegistrations", registrationService.getTotalRegistrations());
        model.addAttribute("popularEvents", registrationService.getPopularEvents());
        return "admin/statistics";
    }
}
