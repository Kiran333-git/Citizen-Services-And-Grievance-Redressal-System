package com.cms.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
public class Grievance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int grievanceId;

    @NotNull(message = "Citizen ID is required")
    @Positive(message = "Citizen ID must be greater than 0")
    private Long citizenId;

    @NotNull(message = "Department is required")
    @Enumerated(EnumType.STRING)
    private GrievanceDepartment department;

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject;
    private LocalDate filedDate;

    @Size(max = 500, message = "Feedback must not exceed 500 characters")
    private String feedback;

    @Enumerated(EnumType.STRING)
    private GrievanceStatus grievanceStatus;

    public GrievanceStatus getGrievanceStatus() {
        return grievanceStatus;
    }

    public void setGrievanceStatus(GrievanceStatus grievanceStatus) {
        this.grievanceStatus = grievanceStatus;
    }

    public LocalDate getFiledDate() {
        return filedDate;
    }

    public void setFiledDate(LocalDate filedDate) {
        this.filedDate = filedDate;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public GrievanceDepartment getDepartment() {
        return department;
    }

    public void setDepartment(GrievanceDepartment department) {
        this.department = department;
    }

    public Long getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(Long citizenId) {
        this.citizenId = citizenId;
    }

    public int getGrievanceId() {
        return grievanceId;
    }

    public void setGrievanceId(int grievanceId) {
        this.grievanceId = grievanceId;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
