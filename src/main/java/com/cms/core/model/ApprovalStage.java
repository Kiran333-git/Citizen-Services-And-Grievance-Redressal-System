

package com.cms.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Entity
@Table(
        name = "approval_stage",
        uniqueConstraints = @UniqueConstraint(name = "uk_approval_stage_request_id", columnNames = "request_id")
)
public class ApprovalStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer stageId;

    @NotNull
    @Positive
    @Column(nullable = false, unique = true)
    private Integer requestId;

    private String department;

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @NotBlank
    @Column(nullable = false, length = 100)
    private String citizenName;

    @NotBlank
    @Column(nullable = false, length = 300)
    private String issueAddressed;

    // Admin enters this while actioning. Keep nullable in DB for initial pending records.
    @Column(length = 100)
    private String approverName;

    @Column(nullable = false)
    private LocalDate actionDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StageStatus stageStatus;

    @Column(length = 500)
    private String remarks;

    public ApprovalStage() {
    }

    public Integer getStageId() {
        return stageId;
    }

    public void setStageId(Integer stageId) {
        this.stageId = stageId;
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getIssueAddressed() {
        return issueAddressed;
    }

    public void setIssueAddressed(String issueAddressed) {
        this.issueAddressed = issueAddressed;
    }

    public String getApproverName() {
        return approverName;
    }

    public void setApproverName(String approverName) {
        this.approverName = approverName;
    }

    public LocalDate getActionDate() {
        return actionDate;
    }

    public void setActionDate(LocalDate actionDate) {
        this.actionDate = actionDate;
    }

    public StageStatus getStageStatus() {
        return stageStatus;
    }

    public void setStageStatus(StageStatus stageStatus) {
        this.stageStatus = stageStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}