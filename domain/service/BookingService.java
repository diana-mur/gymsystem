package com.gymsystem.domain.service;

import com.gymsystem.domain.model.*;
import com.gymsystem.domain.repository.*;
import java.util.List;

public class BookingService {
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MembershipRepository membershipRepository;
    
    public BookingService() {
        this.userRepository = new UserRepository();
        this.workoutRepository = new WorkoutRepository();
        this.membershipRepository = new MembershipRepository();
    }
    
    public BookingService(UserRepository userRepository, 
                         WorkoutRepository workoutRepository,
                         MembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.membershipRepository = membershipRepository;
    }
    
    public boolean bookWorkoutForClient(Long clientId, Long workoutId) {
        User user = userRepository.findById(clientId).orElse(null);
        Workout workout = workoutRepository.findById(workoutId).orElse(null);
        
        if (!(user instanceof Client) || workout == null) {
            return false;
        }
        
        Client client = (Client) user;
        
        // Проверка абонемента
        Membership membership = client.getMembership();
        if (membership == null || !membership.isValid()) {
            return false;
        }
        
        // Использование занятия из абонемента
        if (!membership.useWorkout()) {
            return false;
        }
        
        // Бронирование
        if (client.bookWorkout(workout)) {
            workoutRepository.save(workout);
            userRepository.save(client);
            membershipRepository.save(membership);
            return true;
        }
        
        return false;
    }
    
    public boolean cancelBookingForClient(Long clientId, Long workoutId) {
        User user = userRepository.findById(clientId).orElse(null);
        Workout workout = workoutRepository.findById(workoutId).orElse(null);
        
        if (!(user instanceof Client) || workout == null) {
            return false;
        }
        
        Client client = (Client) user;
        
        if (client.cancelWorkout(workout)) {
            // Возврат занятия в абонемент
            Membership membership = client.getMembership();
            if (membership != null) {
                membership.addWorkouts(1);
                membershipRepository.save(membership);
            }
            
            workoutRepository.save(workout);
            userRepository.save(client);
            return true;
        }
        
        return false;
    }
    
    public List<Workout> getClientBookings(Long clientId) {
        User user = userRepository.findById(clientId).orElse(null);
        if (user instanceof Client) {
            return ((Client) user).getBookedWorkouts();
        }
        return List.of();
    }
    
    public double calculateWorkoutRevenue(Long workoutId) {
        Workout workout = workoutRepository.findById(workoutId).orElse(null);
        return workout != null ? workout.calculateRevenue() : 0.0;
    }
    
    public double calculateTotalRevenue() {
        return workoutRepository.findAll().stream()
                .mapToDouble(Workout::calculateRevenue)
                .sum();
    }
    
    public int getTotalBookings() {
        return workoutRepository.findAll().stream()
                .mapToInt(w -> w.getParticipants().size())
                .sum();
    }
    
    public double getAverageOccupancyRate() {
        List<Workout> workouts = workoutRepository.findPastWorkouts();
        if (workouts.isEmpty()) {
            return 0.0;
        }
        
        return workouts.stream()
                .mapToDouble(Workout::calculateOccupancyRate)
                .average()
                .orElse(0.0);
    }
}