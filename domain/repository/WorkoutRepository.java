package com.gymsystem.domain.repository;

import com.gymsystem.domain.model.Workout;
import java.time.LocalDateTime;
import java.util.List;

public class WorkoutRepository extends FileRepository<Workout, Long> {
    
    public WorkoutRepository() {
        super("workouts.dat");
    }
    
    @Override
    protected void updateNextId() {
        nextId = items.stream()
                .mapToLong(Workout::getId)
                .max()
                .orElse(0L) + 1;
    }
    
    @Override
    protected Long getItemId(Workout item) {
        return item.getId();
    }
    
    @Override
    protected void setId(Workout item, Long id) {
        // Так как у Workout нет сеттера для id, создадим метод рефлексии
        try {
            java.lang.reflect.Field field = Workout.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(item, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set workout ID", e);
        }
    }
    
    @Override
    protected void incrementId() {
        if (nextId == null) {
            nextId = 1L;
        } else {
            nextId++;
        }
    }
    
    public List<Workout> findAvailableWorkouts() {
        return items.stream()
                .filter(Workout::hasAvailableSlots)
                .filter(w -> w.getStartTime().isAfter(LocalDateTime.now()))
                .toList();
    }
    
    public List<Workout> findByTrainer(Long trainerId) {
        return items.stream()
                .filter(w -> w.getTrainer().getId().equals(trainerId))
                .toList();
    }
    
    public List<Workout> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return items.stream()
                .filter(w -> !w.getStartTime().isBefore(start) 
                          && !w.getStartTime().isAfter(end))
                .toList();
    }
    
    public List<Workout> findByType(Workout.WorkoutType type) {
        return items.stream()
                .filter(w -> w.getType() == type)
                .toList();
    }
    
    public List<Workout> findUpcomingWorkouts() {
        return items.stream()
                .filter(w -> w.getStartTime().isAfter(LocalDateTime.now()))
                .sorted((w1, w2) -> w1.getStartTime().compareTo(w2.getStartTime()))
                .toList();
    }
    
    public List<Workout> findPastWorkouts() {
        return items.stream()
                .filter(w -> w.getStartTime().isBefore(LocalDateTime.now()))
                .sorted((w1, w2) -> w2.getStartTime().compareTo(w1.getStartTime()))
                .toList();
    }
}