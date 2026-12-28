package com.cms.core.controller;

import com.cms.core.model.Citizen;
import com.cms.core.service.CitizenService;
import com.cms.core.service.ServiceRequestService;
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

@Controller  //makes this class as a Spring MVC Controller
@RequestMapping("/citizen")
public class CitizenController {
    private static final Logger logger = LoggerFactory.getLogger(CitizenController.class);

    @Autowired
    private CitizenService citizenService;

    @Autowired
    private ServiceRequestService serviceRequestService;

    @Autowired
    private GrievanceService grievanceService;

    @GetMapping("/regform")
    public String citizenRegisteration(Model model) {
        model.addAttribute("citizen", new Citizen());
        return "citizen/citizenReg-form";
    }

    @GetMapping("/login-form")
    public String loginForm(HttpSession session, Model model) {
        Boolean notRegisteredFlag = (Boolean) session.getAttribute("notRegistered");

        if (notRegisteredFlag != null && notRegisteredFlag) {
            model.addAttribute("showNotRegisteredPopup", true);
            session.removeAttribute("notRegistered");
        } else {
            model.addAttribute("showNotRegisteredPopup", false);
        }
        return "auth/login-form";
    }


    @PostMapping("/submit-form")
    public String submitForm(@Valid @ModelAttribute Citizen citizen, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            logger.warn("Citizen registration validation failed for fullName={}", citizen.getFullName());
            return "citizen/citizenReg-form";
        }
        try {
            citizenService.registerCitizen(citizen);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("nationalIdNumber", "duplicate.citizen.nationalIdNumber", ex.getMessage());
            logger.warn("Citizen registration rejected for Aadhaar={} reason={}", citizen.getNationalIdNumber(), ex.getMessage());
            return "citizen/citizenReg-form";
        }
        logger.info("Citizen registered successfully with nationalId={}", citizen.getNationalIdNumber());
        return "redirect:/citizen/login-form";
    }

    @PostMapping("/viewForm")
    public String viewForm(@RequestParam String fullName, @RequestParam String nationalIdNumber,
                           HttpSession session) {
        Citizen citizen = citizenService.findCitizen(fullName, nationalIdNumber);
        if (citizen != null) {
            // SAVE CITIZEN IN SESSION, then PRG-redirect to the GET profile endpoint
            // so the browser history never contains a POST URL (fixes the Back button).
            session.setAttribute("loggedInCitizen", citizen);
            session.setAttribute("loggedInCitizenId", citizen.getId());
            logger.info("Citizen login successful for citizenId={}", citizen.getId());
            return "redirect:/citizen/profile";
        }
        logger.warn("Citizen login failed for fullName={}", fullName);

        // --- START OF CHANGE BY GEMINI ---
        // Previous Code:
        // session.setAttribute("not registered",true);
        // return "redirect:/citizen/login-form";

        // New Logic: Key changed from "not registered" to camelCase "notRegistered" to match HTML parsing variables context
        session.setAttribute("notRegistered", true);
        return "redirect:/citizen/login-form";
        // --- END OF CHANGE BY GEMINI ---
    }

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized profile access attempt without citizen session");
            return "redirect:/citizen/login-form";
        }
        model.addAttribute("citizen", citizen);
        model.addAttribute("serviceRequests", serviceRequestService.getServicesByCitizenId(Math.toIntExact(citizen.getId())));
        model.addAttribute("grievances", grievanceService.getGrievancesByCitizenId(citizen.getId()));
        logger.debug("Rendering citizen profile for citizenId={}", citizen.getId());
        return "citizen/new-citizen-profile";
    }
}
