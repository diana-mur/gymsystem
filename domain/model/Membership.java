package com.gymsystem.domain.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Membership implements Serializable {

    private Long id;
    private Client client;
    private MembershipType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private double price;
    private int remainingWorkouts;

    public enum MembershipType {
        SINGLE(1, 1, 15.0),
        MONTHLY(30, 12, 50.0),
        QUARTERLY(90, 30, 130.0),
        ANNUAL(365, 120, 450.0);

        private final int daysValid;
        private final int workoutsIncluded;
        private final double basePrice;

        MembershipType(int daysValid, int workoutsIncluded, double basePrice) {
            this.daysValid = daysValid;
            this.workoutsIncluded = workoutsIncluded;
            this.basePrice = basePrice;
        }

        public int getDaysValid() {
            return daysValid;
        }

        public int getWorkoutsIncluded() {
            return workoutsIncluded;
        }

        public double getBasePrice() {
            return basePrice;
        }
    }

    public Membership(Long id, Client client, MembershipType type) {
        this.id = id;
        this.client = client;
        this.type = type;
        this.startDate = LocalDate.now();
        this.endDate = startDate.plusDays(type.getDaysValid());
        this.remainingWorkouts = type.getWorkoutsIncluded();
        this.price = type.getBasePrice();
    }

    public Membership(Long id, Client client, MembershipType type,
            LocalDate startDate, int remainingWorkouts) {
        this.id = id;
        this.client = client;
        this.type = type;
        this.startDate = startDate;
        this.endDate = startDate.plusDays(type.getDaysValid());
        this.remainingWorkouts = remainingWorkouts;
        this.price = type.getBasePrice();
    }

    public boolean isValid() {
        return LocalDate.now().isBefore(endDate) && remainingWorkouts > 0;
    }

    public boolean useWorkout() {
        if (isValid()) {
            remainingWorkouts--;
            return true;
        }
        return false;
    }

    public void extend(int days) {
        this.endDate = this.endDate.plusDays(days);
    }

    public void addWorkouts(int count) {
        this.remainingWorkouts += count;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public MembershipType getType() {
        return type;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double getPrice() {
        return price;
    }

    public int getRemainingWorkouts() {
        return remainingWorkouts;
    }

    public void setRemainingWorkouts(int remainingWorkouts) {
        this.remainingWorkouts = remainingWorkouts;
    }

    public int getDaysUntilExpiration() {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }
}
