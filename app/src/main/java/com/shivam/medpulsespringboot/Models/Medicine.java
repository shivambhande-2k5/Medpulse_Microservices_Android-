package com.shivam.medpulsespringboot.Models;

import com.google.gson.annotations.SerializedName;

public class Medicine {

    private Long id;
    private String name;
    private String amount;
    private String unit;
    private String reminderTime;

    @SerializedName("isBeforeFood")
    private Boolean isBeforeFood;

    private String patientId;
    private String medicineId;
    private String status;

    public Medicine() {}

    public Medicine(Long id, String name, String amount, String unit, String reminderTime, Boolean isBeforeFood, String patientId) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.unit = unit;
        this.reminderTime = reminderTime;
        this.isBeforeFood = isBeforeFood;
        this.patientId = patientId;
    }

    public Medicine(Long id, String name, String amount, String unit, String reminderTime, Boolean isBeforeFood, String patientId, String medicineId, String status) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.unit = unit;
        this.reminderTime = reminderTime;
        this.isBeforeFood = isBeforeFood;
        this.patientId = patientId;
        this.medicineId = medicineId;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAmount() {
        return amount;
    }

    public String getUnit() {
        return unit;
    }

    public String getReminderTime() {
        return reminderTime;
    }

    public Boolean getIsBeforeFood() {
        return isBeforeFood;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }

    public void setIsBeforeFood(Boolean isBeforeFood) {
        this.isBeforeFood = isBeforeFood;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}