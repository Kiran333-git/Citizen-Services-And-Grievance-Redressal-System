package com.cms.core.repository;

import com.cms.core.model.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Integer> {
    List<Grievance> findByCitizenId(Long citizenId);
}