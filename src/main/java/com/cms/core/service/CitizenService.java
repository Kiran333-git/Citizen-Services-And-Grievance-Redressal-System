package com.cms.core.service;

import com.cms.core.model.Citizen;
import com.cms.core.repository.CitizenRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CitizenService {
     @Autowired
    private CitizenRepo citizenRepo;


    //Register a new citizen
     public void registerCitizen(Citizen citizen){
         if (citizenRepo.existsByNationalIdNumber(citizen.getNationalIdNumber())) {
             throw new IllegalArgumentException("Citizen with this Aadhaar number is already registered");
         }
          citizen.setVerificationStatus("PENDING");
        citizenRepo.save(citizen);
     }


     //To get a detail about a particular citizen
     public Citizen getCitizen(Long id){
       return  citizenRepo.findById(id).orElse(null);
     }

    public  Citizen updateCitizen(Long id,Citizen data){
         Citizen citizen=citizenRepo.findById(id).orElse(null);

         if(citizen !=null){
             citizen.setFullName(data.getFullName());
           citizen.setDateOfBirth(data.getDateOfBirth());
           citizen.setDistrict(data.getDistrict());
           citizen.setNationalIdNumber(data.getNationalIdNumber());

          return citizenRepo.save(citizen);
         }
         return null;
    }

    //dummy-verification
    public  Citizen verifyCitizen(Long id){
         Citizen citizen=citizenRepo.findById(id).orElse(null);
         if(citizen!=null){
             citizen.setVerificationStatus("VERIFIED");
             return citizenRepo.save(citizen);
         }
         return null;
    }

    public Citizen findCitizen(String name){
         return citizenRepo.findByfullName(name);
    }

    public Citizen findCitizen(String fullName, String nationalIdNumber) {
         return citizenRepo.findTopByFullNameAndNationalIdNumberOrderByIdDesc(fullName, nationalIdNumber);
     }

}
