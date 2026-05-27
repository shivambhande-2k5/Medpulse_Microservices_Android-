package com.shivam.medpulsespringboot.Models;

public class ConnectPatientRequest {
    private String caregiverEmail;
    private String patientId;

    public ConnectPatientRequest(String caregiverEmail, String patientId) {
        this.caregiverEmail = caregiverEmail;
        this.patientId = patientId;
    }
}