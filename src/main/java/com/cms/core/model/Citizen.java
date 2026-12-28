package com.cms.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
@Table(name = "Citizen", uniqueConstraints = {
        @UniqueConstraint(name = "uk_citizen_national_id", columnNames = "nationalIdNumber")
})
public class Citizen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    
    @NotBlank(message = "Enter Aadhaar card no")
    @Pattern(regexp = "^\\d{12}$", message = "Enter Aadhar no of 12 digits")
    @Column(nullable = false, unique = true, length = 12)
    private String nationalIdNumber;
    
   @PastOrPresent(message = "Date of birth must be in the past or present")
    private LocalDate dateOfBirth;
    
    @NotBlank(message = "District is required")
    private String district;
    
    private String verificationStatus;


    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNationalIdNumber(String nationalIdNumber) {
        this.nationalIdNumber = nationalIdNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
