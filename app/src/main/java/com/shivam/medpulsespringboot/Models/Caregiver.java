package com.shivam.medpulsespringboot.Models;

public class Caregiver {
    private String id;
    private String name;
    private String password;
    private String email;
    private String patientId;
    private String caregiverId;
    private String createdAt;


    public Caregiver() {}

    // Constructor update
    public Caregiver(String name, String email, String phone, String patientId) {
        this.name = name;
        this.email = email;
        this.patientId = patientId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    // Password security ke liye storage mein handle karenge
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(String caregiverId) {
        this.caregiverId = caregiverId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
