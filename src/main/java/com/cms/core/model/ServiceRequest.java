package com.cms.core.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Arrays;

@Entity
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int requestId;

    private int citizenId;


    @NotBlank(message = "Please chose service Type")
    private  String serviceType;

    private LocalDate submissionDate;


    //BLOB= binary large object
    // binary data store in java in array of type byte!

    //large binaryobject
    @Lob
    // using mediumblob we can store upto 16mb  size file in the db !!!!!!
    @Column(columnDefinition = "MEDIUMBLOB")
    private  byte[] supportingDocuments;


    @Enumerated(EnumType.STRING)   // this annotation is required to store the data of reqstatus
    // as string in the db, without this it will get stored int values  like 0,1,2,3
    private  RequestStatus requestStatus;
    public  enum RequestStatus{

        SUBMITTED,
        UNDER_REVIEW,
        APPROVED,
        REJECTED
        }

    public ServiceRequest() {

    }

    @Override
    public String toString() {
        return "ServiceRequest{" +
                "requestId=" + requestId +
                ", citizenId=" + citizenId +
                ", serviceType='" + serviceType + '\'' +
                ", submissionDate=" + submissionDate +
                ", supportingDocuments=" + Arrays.toString(supportingDocuments) +
                ", requestStatus=" + requestStatus +
                '}';
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(int citizenId) {
        this.citizenId = citizenId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(LocalDate submissionDate) {
        this.submissionDate = submissionDate;
    }

    public byte[] getSupportingDocuments() {
        return supportingDocuments;
    }

    public void setSupportingDocuments(byte[] supportingDocuments) {
        this.supportingDocuments = supportingDocuments;
    }

    public RequestStatus getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(RequestStatus requestStatus) {
        this.requestStatus = requestStatus;
    }
}
