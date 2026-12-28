package com.cms.core.repository;

import com.cms.core.model.Citizen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CitizenRepo  extends JpaRepository<Citizen,Long> {
  Citizen findByfullName(String fullName);

  Citizen findTopByFullNameAndNationalIdNumberOrderByIdDesc(String fullName, String nationalIdNumber);

  boolean existsByNationalIdNumber(String nationalIdNumber);
}
