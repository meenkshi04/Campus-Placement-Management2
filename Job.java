package com.codegnan.app.javaapp15.program;

public class Job {

    private int jobId;
    private String companyName;
    private String jobTitle;
    private double minPercentage;

    public Job(int jobId, String companyName,
               String jobTitle, double minPercentage) {

        this.jobId = jobId;
        this.companyName = companyName;
        this.jobTitle = jobTitle;
        this.minPercentage = minPercentage;
    }

    public int getJobId() {
        return jobId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public double getMinPercentage() {
        return minPercentage;
    }
}