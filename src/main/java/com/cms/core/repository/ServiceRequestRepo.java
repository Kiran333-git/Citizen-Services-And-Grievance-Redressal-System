package com.cms.core.repository;

import com.cms.core.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
//Jpa repository takes two things-Entity class and primary key type
public interface ServiceRequestRepo extends JpaRepository<ServiceRequest,Integer> {
    List<ServiceRequest> findByCitizenId(int citizenId);
    List<ServiceRequest> findByServiceTypeIgnoreCase(String serviceType);
}
