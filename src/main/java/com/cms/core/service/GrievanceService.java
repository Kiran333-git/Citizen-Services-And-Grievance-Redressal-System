package com.cms.core.service;

import com.cms.core.model.Grievance;
import com.cms.core.model.Grievance;
import com.cms.core.model.GrievanceStatus;
import com.cms.core.repository.GrievanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
public class GrievanceService {

    @Autowired
    private GrievanceRepository repo;

    public Grievance logGrievance(Grievance g) {
        g.setGrievanceStatus(GrievanceStatus.OPEN);   // was "OPEN"
        g.setFiledDate(LocalDate.now());
        return repo.save(g);
    }

    public Grievance assignGrievance(int id) {
        Grievance g = repo.findById(id).orElseThrow();
        g.setGrievanceStatus(GrievanceStatus.ASSIGNED); // was "ASSIGNED"
        return repo.save(g);
    }

    public Grievance updateStatus(int id, String status) {
        Grievance g = repo.findById(id).orElseThrow();
        g.setGrievanceStatus(GrievanceStatus.valueOf(status)); // converts String → enum
        return repo.save(g);
    }

    public Grievance closeGrievance(int id) {
        Grievance g = repo.findById(id).orElseThrow();
        g.setGrievanceStatus(GrievanceStatus.CLOSED);  // was "CLOSED"
        return repo.save(g);
    }

    // Get grievance
    public Grievance getById(int id) {
        return repo.findById(id).orElseThrow();
    }

    // Get all grievances for officer dashboard
    public List<Grievance> getAllGrievances() {
        return repo.findAll();
    }

    public List<Grievance> getGrievancesByCitizenId(Long citizenId) {
        return repo.findByCitizenId(citizenId);
    }

    public Grievance submitCitizenFeedback(int grievanceId, Long citizenId, String feedback) {
        Grievance grievance = repo.findById(grievanceId).orElseThrow();
        if (!grievance.getCitizenId().equals(citizenId)) {
            throw new IllegalArgumentException("Unauthorized grievance access");
        }
        if (grievance.getGrievanceStatus() != GrievanceStatus.RESOLVED
                && grievance.getGrievanceStatus() != GrievanceStatus.CLOSED) {
            throw new IllegalArgumentException("Feedback allowed only after grievance is resolved or closed");
        }
        if (!StringUtils.hasText(feedback)) {
            throw new IllegalArgumentException("Feedback cannot be blank");
        }

        grievance.setFeedback(feedback.trim());
        return repo.save(grievance);
    }
}
