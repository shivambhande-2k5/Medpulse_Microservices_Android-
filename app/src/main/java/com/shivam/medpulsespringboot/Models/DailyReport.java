package com.shivam.medpulsespringboot.Models;

public class DailyReport {
    private String date;
    private int takenCount;
    private int skippedCount;
    private int totalCount;

    public String getDate() {
        return date;
    }

    public int getTakenCount() {
        return takenCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }
}