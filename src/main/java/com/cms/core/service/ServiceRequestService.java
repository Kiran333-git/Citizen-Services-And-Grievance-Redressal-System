package com.cms.core.service;


import com.cms.core.model.ServiceRequest;
import com.cms.core.model.ServiceRequest.RequestStatus;
import com.cms.core.repository.ServiceRequestRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServiceRequestService {
    @Autowired
    private ServiceRequestRepo repo;   // creating object  of ServiceRequestRepo class



    // this will submit the application created by the citizen
    public ServiceRequest submitApplication(ServiceRequest request) {
        request.setSubmissionDate(LocalDate.now());
        request.setRequestStatus(RequestStatus.SUBMITTED);
        return repo.save(request);


    }

    public ServiceRequest updateRequestServiceStatus(int requestId) {
        ServiceRequest request = repo.findById(requestId).get();

        request.setRequestStatus(RequestStatus.UNDER_REVIEW);



        return repo.save(request);


    }

    public ServiceRequest findRequestById(int requestId) {

        return repo.findById(requestId).get();
    }


    public ServiceRequest getServiceRequestById(int id) {
        return repo.findById(id).orElse(null); // this will search for the service request with this given id

    }

    public List<ServiceRequest> getAllServices() {
        return repo.findAll();

    }

    // New convenience method used by analytics service
    public List<ServiceRequest> getRequestsByServiceType(String serviceType) {
        return repo.findByServiceTypeIgnoreCase(serviceType);
    }

    public void approveDocument(int requestId) {


        ServiceRequest serviceRequest = repo.findById(requestId).get();
        serviceRequest.setRequestStatus(RequestStatus.APPROVED);

        repo.save(serviceRequest);


    }

    public void rejectDocument(int requestId) {

        ServiceRequest serviceRequest = repo.findById(requestId).get();

        serviceRequest.setRequestStatus(RequestStatus.REJECTED);

        repo.save(serviceRequest);

    }

    public ServiceRequest getApplicationStatus(int requestId) {

        ServiceRequest serviceRequest = repo.findById(requestId).orElse(null);

        return serviceRequest;


    }

    public List<ServiceRequest> getServicesByCitizenId(int citizenId) {
        return repo.findByCitizenId(citizenId);
    }


}
