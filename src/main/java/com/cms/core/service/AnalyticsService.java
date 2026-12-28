package com.cms.core.service;

import com.cms.core.exceptions.InvalidMetricCalculationException;
import com.cms.core.exceptions.ResourceNotFoundException;
import com.cms.core.model.*;
import com.cms.core.repository.SlaAnalyticsRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);
    private static final long DEFAULT_SLA_THRESHOLD_DAYS = 5;

    private final SlaAnalyticsRepo slaAnalyticsRepo;
    private final ServiceRequestService serviceRequestService;
    private final WorkflowService workflowService;

    public AnalyticsService(ServiceRequestService serviceRequestService,
                            WorkflowService workflowService,
                            SlaAnalyticsRepo slaAnalyticsRepo) {
        this.serviceRequestService = serviceRequestService;
        this.workflowService = workflowService;
        this.slaAnalyticsRepo = slaAnalyticsRepo;
    }

    /**
     * Backwards-compatible wrapper expected by controllers. Keeps original implementation separated.
     */
    public SlaMetric slaComplianceRate(String department, String serviceType, String reportingMonth) {
        return calculateAndSaveSlaCompliance(department, serviceType, reportingMonth);
    }

    @Transactional
    public SlaMetric calculateAndSaveSlaCompliance(String department, String serviceType, String month) {
        // 1. Fetch only the relevant requests from DB
        List<ServiceRequest> filteredRequests = serviceRequestService.getRequestsByServiceType(serviceType);
        if (filteredRequests == null || filteredRequests.isEmpty()) {
            logger.warn("No service requests found for type: {}", serviceType);
            throw new ResourceNotFoundException("No service requests found for service type: "+serviceType);
        }

       // Use Integer (entity requestId is int) to match repository signatures
        List<Integer> requestIds = filteredRequests.stream()
                .map(ServiceRequest::getRequestId)
                .collect(Collectors.toList());

        // 2. Fetch only the matching stages for these requests and department (O(1) map lookup later)
        Map<Integer, List<ApprovalStage>> stagesByRequestId = workflowService.getStagesByRequestIdsAndDepartment(requestIds, department)
                .stream()
                .collect(Collectors.groupingBy(ApprovalStage::getRequestId));

        long allowedThreshold = getSlaThreshold(department, serviceType);

        long totalActionedStages = 0;
        long totalDaysAcrossStages = 0;
        long compliantStagesCount = 0;

        // 3. Single pass calculations over scoped data
        for (ServiceRequest request : filteredRequests) {
            List<ApprovalStage> matchingStages = stagesByRequestId.getOrDefault(request.getRequestId(), Collections.emptyList());

            if (request.getSubmissionDate() == null) {
                logger.debug("Skipping request ID {} due to missing submission date.", request.getRequestId());
                continue;
            }

            for (ApprovalStage stage : matchingStages) {
                if (stage.getActionDate() == null) continue; // Skip if stage isn't completed yet

                long turnAroundDays = ChronoUnit.DAYS.between(request.getSubmissionDate(), stage.getActionDate());
                totalDaysAcrossStages += turnAroundDays;
                totalActionedStages++;

                if (turnAroundDays <= allowedThreshold) {
                    compliantStagesCount++;
                }
            }
        }

        if (totalActionedStages == 0) {
            logger.warn("No completed approval stages found for department: {} and service: {}", department, serviceType);
            throw new InvalidMetricCalculationException("Cannot calculate SLA compliance: No completed approval stages found for department '" + department + "' and service '" + serviceType + "'.");
        }

        // 4. Calculate final clean metrics based on completed actions
        double averageTurnAroundDays = (double) totalDaysAcrossStages / totalActionedStages;
        double complianceRate = ((double) compliantStagesCount / totalActionedStages) * 100.0;

        SlaMetric metric = new SlaMetric();
        metric.setDepartment(department);
        metric.setReportingMonth(month);
        metric.setServiceType(serviceType);
        metric.setSlaComplianceRate(Math.round(complianceRate * 100.0) / 100.0);
        metric.setAverageTurnaroundDays(Math.round(averageTurnAroundDays * 100.0) / 100.0);

        return slaAnalyticsRepo.save(metric);
    }

    /**
     * Backwards-compatible flagService called by controller. reportingMonth is accepted for compatibility.
     */
    public long flagService(String department, String serviceType, String reportingMonth) {
        return flagServiceBreaches(department, serviceType);
    }

    @Transactional
    public long flagServiceBreaches(String department, String serviceType) {
        List<ServiceRequest> requests = serviceRequestService.getRequestsByServiceType(serviceType);
        if (requests == null || requests.isEmpty()) return 0;

        List<Integer> requestIds = requests.stream().map(ServiceRequest::getRequestId).collect(Collectors.toList());
        List<ApprovalStage> stages = workflowService.getStagesByRequestIdsAndDepartment(requestIds, department);

        Map<Integer, LocalDate> submissionDateMap = requests.stream()
                .filter(r -> r.getSubmissionDate() != null)
                .collect(Collectors.toMap(ServiceRequest::getRequestId, ServiceRequest::getSubmissionDate));

        long allowedThreshold = getSlaThreshold(department, serviceType);
        long breachesCount = 0;

        for (ApprovalStage stage : stages) {
            LocalDate submissionDate = submissionDateMap.get(stage.getRequestId());
            LocalDate actionDate = stage.getActionDate() != null ? stage.getActionDate() : LocalDate.now();

            if (submissionDate != null) {
                long turnAroundDays = ChronoUnit.DAYS.between(submissionDate, actionDate);
                if (turnAroundDays > allowedThreshold && stage.getStageStatus() != StageStatus.ESCALATED) {
                    stage.setStageStatus(StageStatus.ESCALATED);
                    breachesCount++;
                }
            }
        }

        // Assuming workflowService exposes a bulk save to commit status updates efficiently
        if (breachesCount > 0) {
            workflowService.saveAllStages(stages);
        }

        return breachesCount;
    }

    /**
     * Refactored helper method to get turnaround metrics dynamically without hardcoded months.
     */
    public double getAverageTurnaround(String department, String month) {
        List<SlaMetric> metrics = slaAnalyticsRepo.findByDepartmentAndReportingMonth(department, month);
        if (metrics == null || metrics.isEmpty()) {
            return 0.0;
        }

        return metrics.stream()
                .mapToDouble(SlaMetric::getAverageTurnaroundDays)
                .average()
                .orElse(0.0);
    }

    /**
     * Controller-friendly getters that the current UI expects.
     */
    public double getVerificationTurnAroundDays() {
        // use current month name as reportingMonth (simple heuristic)
        String month = String.valueOf(java.time.LocalDate.now().getMonth());
        return getAverageTurnaround("Verification Department", month);
    }

    public double getDepartmentHeadTurnAroundDays() {
        String month = String.valueOf(java.time.LocalDate.now().getMonth());
        return getAverageTurnaround("Department Head", month);
    }

    public List<ServiceRequest> getData() {
        return getAllData();
    }

    /**
     * Simple getter gateway preserved safely.
     */
    public List<ServiceRequest> getAllData() {
        return serviceRequestService.getAllServices();
    }

    private long getSlaThreshold(String department, String serviceType) {
        return Arrays.stream(ServiceSLA.values())
                .filter(sla -> sla.getService().equalsIgnoreCase(serviceType)
                        && sla.getDepartment().equalsIgnoreCase(department))
                .map(ServiceSLA::getDays)
                .findFirst()
                .orElse(DEFAULT_SLA_THRESHOLD_DAYS);
    }
    
}
