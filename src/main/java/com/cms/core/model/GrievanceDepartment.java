package com.cms.core.model;

public enum GrievanceDepartment {
    ELECTRICITY("Electricity"),
    WATER_SUPPLY("Water Supply"),
    SANITIZATION("Sanitization"),
    ROAD_AND_HIGHWAYS("Road and Highways"),
    HEALTHCARE("Healthcare"),
    EDUCATION("Education"),
    PUBLIC_TRANSPORT("Public Transport"),
    MUNICIPAL_SERVICES("Municipal Services");

    private final String displayName;

    GrievanceDepartment(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

