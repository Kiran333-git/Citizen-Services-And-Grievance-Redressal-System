package com.cms.core.controller;

import com.cms.core.model.ServiceSLA;
import com.cms.core.model.SlaMetric;
import com.cms.core.repository.SlaAnalyticsRepo;
import com.cms.core.service.AnalyticsService;
import com.cms.core.service.ServiceRequestService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final SlaAnalyticsRepo slaAnalyticsRepo;
    private final ServiceRequestService serviceRequestService;

    public AnalyticsController(AnalyticsService analyticsService, SlaAnalyticsRepo slaAnalyticsRepo, ServiceRequestService serviceRequestService){
        this.analyticsService = analyticsService;
        this.slaAnalyticsRepo = slaAnalyticsRepo;
        this.serviceRequestService = serviceRequestService;
    }

    @ModelAttribute
    public void addDropdownOptions(Model model) {

        List<String> departments = Arrays.stream(ServiceSLA.values()).map(ServiceSLA::getDepartment).distinct().toList();
        List<String> services = Arrays.stream(ServiceSLA.values()).map(ServiceSLA::getService).distinct().toList();
        model.addAttribute("departments", departments);
        model.addAttribute("services", services);
    }


    @PostMapping("/sla")
    public String computeSlaCompliance(@ModelAttribute("object") SlaMetric slaMetric, Model model){

        String department = slaMetric.getDepartment();
        String serviceType = slaMetric.getServiceType();
        String reportingMonth = slaMetric.getReportingMonth();

        SlaMetric slaMetric1 = analyticsService.slaComplianceRate(department, serviceType, reportingMonth);

        if(slaMetric1 != null){
            long flags = analyticsService.flagService(department, serviceType, reportingMonth);
            model.addAttribute("complianceRate", slaMetric1.getSlaComplianceRate());
            model.addAttribute("averageTurnAroundDays", slaMetric1.getAverageTurnaroundDays());
            model.addAttribute("breaches", flags);
            model.addAttribute("chartBarData", Arrays.asList(slaMetric1.getAverageTurnaroundDays(), analyticsService.getVerificationTurnAroundDays(), analyticsService.getDepartmentHeadTurnAroundDays(), 4.5));
            model.addAttribute("chartPieData", Arrays.asList(slaMetric1.getSlaComplianceRate(), 100 - slaMetric1.getSlaComplianceRate()));
            model.addAttribute("data", analyticsService.getData());
        } else {
            model.addAttribute("complianceRate", 0);
            model.addAttribute("averageTurnAroundDays", 0);
            model.addAttribute("breaches", 0);
            model.addAttribute("chartBarData", Arrays.asList(0.0, analyticsService.getVerificationTurnAroundDays(), analyticsService.getDepartmentHeadTurnAroundDays(), 0.0));
            model.addAttribute("chartPieData", Arrays.asList(0, 100));
            model.addAttribute("data", serviceRequestService.getAllServices());
        }
        return "analytics-dashboard";
    }


    @GetMapping
    public String getDashboardMetrics( Model model){
        model.addAttribute("object", new SlaMetric());
        model.addAttribute("complianceRate", 100.0);
        model.addAttribute("averageTurnAroundDays", 3.0);
        model.addAttribute("breaches", 0);
        model.addAttribute("chartBarData", Arrays.asList(3.0, analyticsService.getVerificationTurnAroundDays(), analyticsService.getDepartmentHeadTurnAroundDays(), 5.0));
        model.addAttribute("chartPieData", Arrays.asList(100, 0));
        model.addAttribute("data", serviceRequestService.getAllServices());
        return "analytics-dashboard";
    }

}