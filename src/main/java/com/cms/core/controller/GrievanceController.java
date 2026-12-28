package com.cms.core.controller;

import com.cms.core.model.Grievance;
import com.cms.core.model.Citizen;
import com.cms.core.model.GrievanceDepartment;
import com.cms.core.service.GrievanceService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/grievances")
public class GrievanceController {
    private static final Logger logger = LoggerFactory.getLogger(GrievanceController.class);

    @Autowired
    private GrievanceService service;

    @GetMapping("/home")
    public String showRoleHome() {
        return "grievance-home";
    }

    @GetMapping("/citizen/dashboard")
    public String showCitizenDashboard() {
        return "redirect:/citizen/profile";
    }

    @GetMapping("/officer/dashboard")
    public String showOfficerDashboard(Model model) {
        logger.debug("Loading officer grievance dashboard");
        List<Grievance> grievances = service.getAllGrievances();
        model.addAttribute("grievances", grievances);
        return "officer-dashboard";
    }

    @GetMapping("/citizen/log-form")
    public String showCitizenLogForm(Model model, HttpSession session) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized grievance log-form access without citizen session");
            return "redirect:/citizen/login-form";
        }
        Grievance grievance = new Grievance();
        grievance.setCitizenId(citizen.getId());
        model.addAttribute("start", grievance);
        model.addAttribute("departments", GrievanceDepartment.values());
        logger.debug("Loaded grievance form for citizenId={}", citizen.getId());
        return "log-grievance";
    }

    @GetMapping("/citizen/view-form")
    public String showCitizenViewForm() {
        return "view-grievance";
    }

    @GetMapping("/officer/assign-form")
    public String showOfficerAssignForm() {
        return "assign-grievance";
    }

    @GetMapping("/officer/update-form")
    public String showOfficerUpdateForm() {
        return "update-grievance";
    }

    @GetMapping("/officer/close-form")
    public String showOfficerCloseForm() {
        return "close-grievance";
    }

    @GetMapping("/officer/view-form")
    public String showOfficerViewForm() {
        return "view-grievance";
    }

    @GetMapping("/log-form")
    public String showLogForm(Model model) {
        model.addAttribute("start",new Grievance());
        model.addAttribute("departments", GrievanceDepartment.values());
        return "log-grievance";
    }

    @GetMapping("/assign-form")
    public String showAssignForm() {
        return "assign-grievance";
    }

    @GetMapping("/update-form")
    public String showUpdateForm() {
        return "update-grievance";
    }

    @GetMapping("/close-form")
    public String showCloseForm() {
        return "close-grievance";
    }

    @GetMapping("/view-form")
    public String showViewForm() {
        return "view-grievance";
    }

    @PostMapping("/log")
    public String log(@Valid @ModelAttribute("start") Grievance grievance,
                      BindingResult bindingResult,
                      Model model,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized grievance submit attempt without citizen session");
            return "redirect:/citizen/login-form";
        }
        grievance.setCitizenId(citizen.getId());

        if (bindingResult.hasErrors()) {
            logger.warn("Grievance validation failed for citizenId={}", citizen.getId());
            model.addAttribute("departments", GrievanceDepartment.values());
             return "log-grievance";
        }

        Grievance saved = service.logGrievance(grievance);
        logger.info("Grievance logged successfully grievanceId={} citizenId={}", saved.getGrievanceId(), citizen.getId());
        // PRG: redirect so the Back button returns to the log-grievance form, not the POST URL.
        redirectAttributes.addFlashAttribute("grievanceSuccess",
                "Grievance submitted successfully! Your Grievance ID is: " + saved.getGrievanceId());
        return "redirect:/citizen/profile";
    }


    @PostMapping("/assign")
    public String assign(@RequestParam int id, Model model) {
        if (id <= 0) {
            logger.warn("Assign failed: invalid grievanceId={}", id);
            model.addAttribute("message", "Validation failed: Grievance ID must be greater than 0");
            return "result";
        }

        Grievance g = service.assignGrievance(id);
        logger.info("Grievance assigned grievanceId={}", g.getGrievanceId());
        return "redirect:/grievances/officer/dashboard";
    }

    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam String status,
                         Model model) {
        if (id <= 0) {
            logger.warn("Update failed: invalid grievanceId={}", id);
            model.addAttribute("message", "Validation failed: Grievance ID must be greater than 0");
            return "result";
        }
        if (isBlank(status) || !isValidStatus(status)) {
            logger.warn("Update failed: invalid status={} for grievanceId={}", status, id);
            model.addAttribute("message", "Validation failed: Invalid status value");
            return "result";
        }

        Grievance g = service.updateStatus(id, status);
        logger.info("Grievance status updated grievanceId={} status={}", g.getGrievanceId(), g.getGrievanceStatus());
        return "redirect:/grievances/officer/dashboard";
    }

    @PostMapping("/close")
    public String close(@RequestParam int id, Model model) {
        if (id <= 0) {
            logger.warn("Close failed: invalid grievanceId={}", id);
            model.addAttribute("message", "Validation failed: Grievance ID must be greater than 0");
            return "result";
        }

        Grievance g = service.closeGrievance(id);
        logger.info("Grievance closed grievanceId={}", g.getGrievanceId());
        return "redirect:/grievances/officer/dashboard";
    }

    @PostMapping("/citizen/submit-feedback")
    public String submitCitizenFeedback(@RequestParam int grievanceId,
                                        @RequestParam String feedback,
                                        HttpSession session,
                                        Model model) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized grievance feedback submit without citizen session");
            return "redirect:/citizen/login-form";
        }
        try {
            service.submitCitizenFeedback(grievanceId, citizen.getId(), feedback);
            logger.info("Citizen feedback submitted for grievanceId={} citizenId={}", grievanceId, citizen.getId());
            return "redirect:/citizen/profile";
        } catch (IllegalArgumentException ex) {
            logger.warn("Citizen feedback submit failed grievanceId={} citizenId={} reason={}", grievanceId, citizen.getId(), ex.getMessage());
            model.addAttribute("message", ex.getMessage());
            return "result";
        }
    }

    @GetMapping("/view")
    public String get(@RequestParam int id,
                      Model model) {
        if (id <= 0) {
            model.addAttribute("message", "Validation failed: Grievance ID must be greater than 0");
            return "result";
        }

        Grievance g = service.getById(id);
        model.addAttribute("grievance", g);
        return "view-result";
    }

    @ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class})
    public String handleValidationAndLookupErrors(Exception ex, Model model) {
        logger.error("Grievance operation failed", ex);
        model.addAttribute("message", "Operation failed: " + ex.getMessage());
        return "result";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isValidStatus(String status) {
        return "OPEN".equals(status)
                || "ASSIGNED".equals(status)
                || "IN_PROGRESS".equals(status)
                || "RESOLVED".equals(status)
                || "CLOSED".equals(status);
    }
}
