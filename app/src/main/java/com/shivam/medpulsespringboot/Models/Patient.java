package com.shivam.medpulsespringboot.Models;

public class Patient {
    private String name ;
    private String password ;
    private String email ;
    private String phone ;
    private String userId;
    private String patientId;
    private String role;

    public Patient () {
    }

    public Patient (String name, String password, String email, String phone) {
        this.name = name ;
        this.password = password ;
        this.email = email ;
        this.phone = phone ;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone ;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

}

