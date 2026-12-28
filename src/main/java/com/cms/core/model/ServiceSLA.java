package com.cms.core.model;


public enum ServiceSLA {
    B_V("Birth Certificate","Verification Department",2),
    B_A("Birth Certificate","Department Head",3),
    M_V("Marriage Certificate","Verification Department",4),
    M_A("Marriage Certificate","Department Head",3),
    C_V("Caste Certificate","Verification Department",4),
    C_A("Caste Certificate","Department Head",2),
    L_V("License","Verification Department",5),
    L_A("License","Department Head",3);
    private String service;
    private String department;
    private long days;

    ServiceSLA(String service, String department, long days) {
        this.service = service;
        this.department = department;
        this.days = days;
    }

    public String getService() {
        return service;
    }

    public String getDepartment() {
        return department;
    }

    public long getDays() {
        return days;
    }

}
