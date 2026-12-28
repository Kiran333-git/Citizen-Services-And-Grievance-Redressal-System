package com.cms.core.controller;

import com.cms.core.model.ApprovalStage;
import com.cms.core.model.ServiceRequest;
import com.cms.core.service.ServiceRequestService;
import com.cms.core.service.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/workflow")
public class WorkflowController {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowController.class);

    private final WorkflowService workflowService;
    private final ServiceRequestService serviceRequestService;

    public WorkflowController(WorkflowService workflowService, ServiceRequestService serviceRequestService) {
        this.workflowService = workflowService;
        this.serviceRequestService = serviceRequestService;
    }

    @GetMapping
    public String list(Model model) {
        logger.info("Loading workflow stage list");
        // 1. Fetch all real service requests from Mradul's table
        List<ServiceRequest> allRequests = serviceRequestService.getAllServices();

        // 2. Fetch all existing stages from Manya's table
        List<ApprovalStage> existingStages = workflowService.getAllStages();

        // 3. AUTO-PUSH LOOP: Find requests that don't have a workflow stage yet and initialize them!
        if (allRequests != null) {
            for (ServiceRequest req : allRequests) {
                // Check if Manya's table already tracks this request ID
                boolean alreadyTracked = existingStages.stream()
                        .anyMatch(stage -> stage.getRequestId() == req.getRequestId());

                if (!alreadyTracked) {
                    logger.info("Loophole Fixed: Auto-pushing Request ID {} into the workflow tracking pipeline.", req.getRequestId());
                    // Automatically initialize it to a PENDING state right now
                    workflowService.initiateWorkflow(req.getRequestId(), "Verification Department");
                }
            }
        }
        // 4. Re-fetch updated lists to send down to Thymeleaf
        model.addAttribute("stages", workflowService.getAllStages());
        //Fetch the real service requests from Mradul's service table
        model.addAttribute("serviceRequests",serviceRequestService.getAllServices());
        return "list";
    }

    @PostMapping("/approve/{stageId}")
    public String approve(@PathVariable Integer stageId,
                          @RequestParam String approverName,
                          @RequestParam(required = false) String remarks) {
        logger.info("Approve request received for stageId={} by approver={}", stageId, approverName);
        workflowService.approveStage(stageId, approverName, remarks);
        return "redirect:/workflow";
    }

    @PostMapping("/reject/{stageId}")
    public String reject(@PathVariable Integer stageId,
                         @RequestParam String approverName,
                         @RequestParam(required = false) String remarks) {
        logger.info("Reject request received for stageId={} by approver={}", stageId, approverName);
        workflowService.rejectStage(stageId, approverName, remarks);
        return "redirect:/workflow";
    }

    @PostMapping("/escalate/{stageId}")
    public String escalate(@PathVariable Integer stageId,
                           @RequestParam String approverName,
                           @RequestParam(required = false) String remarks) {
        logger.info("Escalate request received for stageId={} by approver={}", stageId, approverName);
        workflowService.escalateStage(stageId, approverName, remarks);
        return "redirect:/workflow";
    }

    @GetMapping("/history")
    public String historySearch() {
        logger.debug("Opening workflow history search page");
        return "history-search";
    }

    @GetMapping("/history/{requestId}")
    public String history(@PathVariable Integer requestId, Model model) {
        logger.info("Fetching workflow history for requestId={}", requestId);
        model.addAttribute("history", workflowService.getWorkflowHistory(requestId));
        model.addAttribute("requestId", requestId);
        return "history";
    }
}