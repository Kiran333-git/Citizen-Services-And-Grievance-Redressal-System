package com.cms.core.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class SlaMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer metricId;

    @Column(name = "department",length = 100,nullable = false)
    private String department;

    @Column(name = "service_type",length = 100,nullable = false)
    private String serviceType;

    @Column(name = "reporting_month",length = 20,nullable = false)
    private String reportingMonth;

    @Column(name = "average_turn_around_days")
    private double averageTurnaroundDays;

    @Column(name = "sla_compliance_rate")
    private double slaComplianceRate;


}
