package com.gymsystem.domain.model;

import java.io.Serializable;

public class Trainer extends User implements Serializable {
    private String specialization;
    private int experienceYears;
    private double rating;
    private String certification;

    public Trainer(Long id, String username, String password, String email,
                   String firstName, String lastName) {
        super(id, username, password, email, firstName, lastName);
        this.rating = 0.0;
        this.experienceYears = 0;
    }

    public Trainer(Long id, String username, String password, String email,
                   String firstName, String lastName, 
                   String specialization, int experienceYears) {
        super(id, username, password, email, firstName, lastName);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.rating = 0.0;
    }

    @Override
    public String getUserRole() {
        return "TRAINER";
    }

    public String getSpecialization() { 
        return specialization; 
    }
    
    public void setSpecialization(String specialization) { 
        this.specialization = specialization; 
    }
    
    public int getExperienceYears() { 
        return experienceYears; 
    }
    
    public void setExperienceYears(int experienceYears) { 
        this.experienceYears = experienceYears; 
    }
    
    public double getRating() { 
        return rating; 
    }
    
    public void setRating(double rating) { 
        this.rating = rating; 
    }
    
    public String getCertification() { 
        return certification; 
    }
    
    public void setCertification(String certification) { 
        this.certification = certification; 
    }

    public void updateRating(double newRating) {
        this.rating = (this.rating * 10 + newRating) / 11;
    }
}
