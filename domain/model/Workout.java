package com.gymsystem.domain.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Workout implements Serializable {
    private Long id;
    private String name;
    private String description;
    private Trainer trainer;
    private Gym gym;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int maxParticipants;
    private List<Client> participants;
    private double price;
    private WorkoutType type;

    public enum WorkoutType {
        YOGA("Йога", "Расслабляющая тренировка"),
        CARDIO("Кардио", "Тренировка для сердечно-сосудистой системы"),
        STRENGTH("Силовая", "Тренировка с отягощениями"),
        CROSSFIT("Кроссфит", "Высокоинтенсивная тренировка"),
        PILATES("Пилатес", "Тренировка для осанки и гибкости"),
        DANCE("Танцы", "Танцевальная тренировка");

        private final String displayName;
        private final String description;

        WorkoutType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() { 
            return displayName; 
        }
        
        public String getDescription() { 
            return description; 
        }
    }

    public Workout(Long id, String name, Trainer trainer, Gym gym,
                   LocalDateTime startTime, LocalDateTime endTime,
                   int maxParticipants, double price, WorkoutType type) {
        this.id = id;
        this.name = name;
        this.trainer = trainer;
        this.gym = gym;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxParticipants = maxParticipants;
        this.price = price;
        this.type = type;
        this.participants = new ArrayList<>();
    }

    public boolean hasAvailableSlots() {
        return participants.size() < maxParticipants;
    }

    public int getAvailableSlots() {
        return maxParticipants - participants.size();
    }

    public boolean addParticipant(Client client) {
        if (hasAvailableSlots() && !participants.contains(client)) {
            participants.add(client);
            return true;
        }
        return false;
    }

    public boolean removeParticipant(Client client) {
        return participants.remove(client);
    }

    public double calculateRevenue() {
        return participants.size() * price;
    }

    public double calculateOccupancyRate() {
        return (double) participants.size() / maxParticipants * 100;
    }

    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public Trainer getTrainer() { 
        return trainer; 
    }
    
    public void setTrainer(Trainer trainer) { 
        this.trainer = trainer; 
    }
    
    public Gym getGym() { 
        return gym; 
    }
    
    public void setGym(Gym gym) { 
        this.gym = gym; 
    }
    
    public LocalDateTime getStartTime() { 
        return startTime; 
    }
    
    public void setStartTime(LocalDateTime startTime) { 
        this.startTime = startTime; 
    }
    
    public LocalDateTime getEndTime() { 
        return endTime; 
    }
    
    public void setEndTime(LocalDateTime endTime) { 
        this.endTime = endTime; 
    }
    
    public int getMaxParticipants() { 
        return maxParticipants; 
    }
    
    public void setMaxParticipants(int maxParticipants) { 
        this.maxParticipants = maxParticipants; 
    }
    
    public List<Client> getParticipants() { 
        return new ArrayList<>(participants); 
    }
    
    public double getPrice() { 
        return price; 
    }
    
    public void setPrice(double price) { 
        this.price = price; 
    }
    
    public WorkoutType getType() { 
        return type; 
    }
    
    public void setType(WorkoutType type) { 
        this.type = type; 
    }
    
    public String getDescription() { 
        return description; 
    }
    
    public void setDescription(String description) { 
        this.description = description; 
    }

    public String getFormattedTime() {
        return startTime.toString() + " - " + endTime.toString();
    }
}
