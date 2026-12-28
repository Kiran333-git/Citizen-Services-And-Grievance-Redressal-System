package com.cms.core.repository;

import com.cms.core.model.SlaMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SlaAnalyticsRepo extends JpaRepository<SlaMetric,Integer> {
    public SlaMetric findByServiceTypeAndDepartment(String serviceType, String department);
    public List<SlaMetric> findByDepartmentAndReportingMonth(String department, String reportingMonth);
}
