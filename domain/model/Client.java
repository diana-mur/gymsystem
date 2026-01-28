package com.gymsystem.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Client extends User implements Serializable {
    private Membership membership;
    private List<Workout> bookedWorkouts;
    private int totalWorkoutsAttended;
    private double fitnessScore;

    public Client(Long id, String username, String password, String email,
                  String firstName, String lastName) {
        super(id, username, password, email, firstName, lastName);
        this.bookedWorkouts = new ArrayList<>();
        this.totalWorkoutsAttended = 0;
        this.fitnessScore = 0.0;
    }

    @Override
    public String getUserRole() {
        return "CLIENT";
    }

    public boolean bookWorkout(Workout workout) {
        if (workout.hasAvailableSlots() && !bookedWorkouts.contains(workout)) {
            bookedWorkouts.add(workout);
            workout.addParticipant(this);
            return true;
        }
        return false;
    }

    public boolean cancelWorkout(Workout workout) {
        if (bookedWorkouts.remove(workout)) {
            workout.removeParticipant(this);
            return true;
        }
        return false;
    }

    public void attendWorkout() {
        totalWorkoutsAttended++;
    }

    public Membership getMembership() { 
        return membership; 
    }
    
    public void setMembership(Membership membership) { 
        this.membership = membership; 
    }
    
    public List<Workout> getBookedWorkouts() { 
        return new ArrayList<>(bookedWorkouts); 
    }
    
    public int getTotalWorkoutsAttended() { 
        return totalWorkoutsAttended; 
    }
    
    public void incrementWorkoutsAttended() { 
        this.totalWorkoutsAttended++; 
    }
    
    public double getFitnessScore() { 
        return fitnessScore; 
    }
    
    public void setFitnessScore(double fitnessScore) { 
        this.fitnessScore = fitnessScore; 
    }
}