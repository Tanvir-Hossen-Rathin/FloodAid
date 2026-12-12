package com.floodaid.floodaidweb.model;

public class MedicalVolunteer extends Volunteer {
    private String specialization;

    public MedicalVolunteer(String username, String password, String name,
                            String phone, String area, String specialization) {
        super(username, password, name, phone, area);
        this.specialization = specialization;
    }

    @Override
    public String getRole() {
        return "MEDICAL_VOLUNTEER";
    }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
}