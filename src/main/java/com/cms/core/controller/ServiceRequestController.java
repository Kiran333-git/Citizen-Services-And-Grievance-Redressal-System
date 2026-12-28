package com.cms.core.controller;

import com.cms.core.model.Citizen;
import com.cms.core.model.ServiceRequest;
import com.cms.core.service.ServiceRequestService;
import com.cms.core.service.WorkflowService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;


@Controller
// if we use @RestController the controller will not look for the html pages
// it will directly print what is in the return statement


@RequestMapping("/services")
public class ServiceRequestController {
    private static final Logger logger = LoggerFactory.getLogger(ServiceRequestController.class);

    @Autowired
    private ServiceRequestService serviceRequestService;
    @Autowired
    private WorkflowService workflowService; // Injecting Manya's Workflow engine


    @Value("${citizen.services}")
    private List<String> serviceList;

    @Value("${citizen.documents}")
    private List<String> documentsList;

    @GetMapping("/applicationForm")
    public String showForm(Model model, HttpSession session) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized application form access without citizen session");
            return "redirect:/citizen/login-form";
        }
        logger.debug("Loading application form for citizenId={}", citizen.getId());

        model.addAttribute("servicerequest", new ServiceRequest());
        model.addAttribute("citizenId", citizen.getId());

        model.addAttribute("services", serviceList);

        model.addAttribute("documents", documentsList);

        return "ApplicationForm";
    }

    @PostMapping("/submitApplicationForm")
    public String submitform(@Valid @ModelAttribute("servicerequest") ServiceRequest request,
                             BindingResult bindingResult,
                             Model model,
                             HttpSession session) {
        Citizen citizen = (Citizen) session.getAttribute("loggedInCitizen");
        if (citizen == null) {
            logger.warn("Unauthorized service application submit without citizen session");
            return "redirect:/citizen/login-form";
        }

        request.setCitizenId(Math.toIntExact(citizen.getId()));

        if (bindingResult.hasErrors()) {
            logger.warn("Service application validation failed for citizenId={}", citizen.getId());

            model.addAttribute("servicerequest", request);
            model.addAttribute("citizenId", citizen.getId());

            model.addAttribute("services", serviceList);

            model.addAttribute("documents", documentsList);
            return "ApplicationForm";
        }

        ServiceRequest savedrequest = serviceRequestService.submitApplication(request);
        logger.info("Service application submitted requestId={} citizenId={}", savedrequest.getRequestId(), citizen.getId());

        // PRG: redirect to a GET endpoint so the Back button goes to the form, not the POST URL.
        return "redirect:/services/applicationSuccess?requestId=" + savedrequest.getRequestId();
    }

    @GetMapping("/applicationSuccess")
    public String showApplicationSuccess(@RequestParam int requestId, Model model) {
        ServiceRequest request = serviceRequestService.getServiceRequestById(requestId);
        model.addAttribute("servicerequest", request);
        logger.debug("Showing application success page for requestId={}", requestId);
        return "success";
    }

    @GetMapping("/documentForm")
    public String showDocumentForm(@RequestParam("id") int id, Model model) {

        // calling the service method
        ServiceRequest request = serviceRequestService.getServiceRequestById(id);


        model.addAttribute("servicerequest", request);


        return "DocumentForm";

    }

    private static final String upload_dir = System.getProperty("user.dir") + "/uploads/";


    @PostMapping("/uploaddocument")
    public String uploadDocument(@RequestParam("supportingDocument") MultipartFile file, @RequestParam("requestId") Integer requestId, Model model) {
        // checking if the file is empty
        if (file.isEmpty()) {
            logger.warn("Upload failed because file is empty for requestId={}", requestId);
            model.addAttribute("message", "file is empty!!");
            return "uploaddocumentresult";
        }

        // ensuring that the file should be pdf
        if(!"application/pdf".equals(file.getContentType())){
            logger.warn("Upload rejected due to invalid content type={} for requestId={}", file.getContentType(), requestId);
            model.addAttribute("message","Only pdf files are allowed!!");
            return  "uploaddocumentresult";
        }
        try {
            ServiceRequest request = serviceRequestService.findRequestById(requestId);
            if(request==null){
                logger.warn("Upload failed because service request not found requestId={}", requestId);
                model.addAttribute("message","Service request not found for ID: "+requestId);
                return "uploaddocumentresult";
            }
            // why doing .getBytes()?? because the datatype of the supporting field is a blob and it stores binary data  we have to do .getByte()

            request.setSupportingDocuments(file.getBytes());


            serviceRequestService.updateRequestServiceStatus(requestId);
             workflowService.initiateWorkflow(requestId, "Verification Department");
            logger.info("Document uploaded and workflow initiated for requestId={}", requestId);

        } catch (Exception e) {
            logger.error("Document upload failed for requestId={}", requestId, e);
            model.addAttribute("message", e.getMessage());
        }
        model.addAttribute("message", "File uploaded successfully!! Wait for the verification process to complete!!");
        return "uploaddocumentresult";


    }


    // only accessbile to admin
    @GetMapping("/verifydocument")
    public String showDocumentVerificationPage(Model model) {

        List<ServiceRequest> servicesList = serviceRequestService.getAllServices();

        model.addAttribute("servicesList", servicesList);


        return "verifyDocument";
    }

    @GetMapping("/viewdocument")

    public ResponseEntity<byte[]> viewDocument(@RequestParam int requestId){
        ServiceRequest request = serviceRequestService.findRequestById(requestId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=document.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(request.getSupportingDocuments());


    }

    @GetMapping("/approveDocument")
    public String approveDocument(@RequestParam("requestId") int requestId) {


        serviceRequestService.approveDocument(requestId);


        return "redirect:/services/verifydocument";

    }

    @GetMapping("/rejectDocument")
    public String rejectDocument(@RequestParam("requestId") int requestId) {

        serviceRequestService.rejectDocument(requestId);


        return "redirect:/services/verifydocument";
    }

    @GetMapping("/applicationStatus")
    public String getApplicationStatus(@RequestParam int requestId, Model model) {

         ServiceRequest request = serviceRequestService.getApplicationStatus(requestId);

        logger.debug("Fetched application status for requestId={}", requestId);
         model.addAttribute("request", request);


        return "applicationStatus";

    }


}
