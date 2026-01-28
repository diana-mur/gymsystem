package com.gymsystem.domain.service;

import com.gymsystem.domain.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class AnalysisService {
    
    public double calculateWorkoutEffectiveness(Workout workout, 
                                               double attendanceWeight,
                                               double revenueWeight,
                                               double satisfactionWeight) {
        if (workout == null) return 0.0;
        
        double attendanceScore = (double) workout.getParticipants().size() / workout.getMaxParticipants();
        double revenueScore = workout.calculateRevenue() / (workout.getMaxParticipants() * workout.getPrice());
        double satisfactionScore = 0.8; // Заглушка
        
        return attendanceWeight * attendanceScore +
               revenueWeight * revenueScore +
               satisfactionWeight * satisfactionScore;
    }
    
    public Map<String, List<Client>> clusterClientsByActivity(List<Client> clients) {
        if (clients == null || clients.isEmpty()) {
            return Map.of();
        }
        
        return clients.stream()
                .collect(Collectors.groupingBy(client -> {
                    int workouts = client.getTotalWorkoutsAttended();
                    if (workouts > 20) return "Активный";
                    else if (workouts > 10) return "Регулярный";
                    else if (workouts > 0) return "Новичок";
                    else return "Неактивный";
                }));
    }
    
    public Map<String, Double> analyzeTrainerPerformance(List<Workout> trainerWorkouts) {
        Map<String, Double> result = new HashMap<>();
        
        if (trainerWorkouts == null || trainerWorkouts.isEmpty()) {
            result.put("Общая выручка", 0.0);
            result.put("Средняя посещаемость", 0.0);
            result.put("Количество тренировок", 0.0);
            result.put("Средняя эффективность", 0.0);
            return result;
        }
        
        double totalRevenue = trainerWorkouts.stream()
                .mapToDouble(Workout::calculateRevenue)
                .sum();
        
        double averageAttendance = trainerWorkouts.stream()
                .mapToDouble(w -> (double) w.getParticipants().size() / w.getMaxParticipants() * 100)
                .average()
                .orElse(0);
        
        double averageEffectiveness = trainerWorkouts.stream()
                .mapToDouble(w -> calculateWorkoutEffectiveness(w, 0.4, 0.4, 0.2))
                .average()
                .orElse(0);
        
        result.put("Общая выручка", totalRevenue);
        result.put("Средняя посещаемость (%)", averageAttendance);
        result.put("Количество тренировок", (double) trainerWorkouts.size());
        result.put("Средняя эффективность", averageEffectiveness * 100);
        
        return result;
    }
    
    public Map<String, Object> analyzeGymPerformance(List<Workout> allWorkouts, 
                                                     List<Membership> allMemberships) {
        Map<String, Object> result = new HashMap<>();
        
        if (allWorkouts == null || allMemberships == null) {
            return result;
        }
        
        // Анализ посещаемости
        long totalParticipants = allWorkouts.stream()
                .mapToLong(w -> w.getParticipants().size())
                .sum();
        
        double averageOccupancy = allWorkouts.stream()
                .mapToDouble(Workout::calculateOccupancyRate)
                .average()
                .orElse(0);
        
        // Анализ абонементов
        long activeMemberships = allMemberships.stream()
                .filter(Membership::isValid)
                .count();
        
        double totalRevenueFromWorkouts = allWorkouts.stream()
                .mapToDouble(Workout::calculateRevenue)
                .sum();
        
        double totalRevenueFromMemberships = allMemberships.stream()
                .mapToDouble(Membership::getPrice)
                .sum();
        
        // Популярные типы тренировок
        Map<Workout.WorkoutType, Long> workoutTypeCount = allWorkouts.stream()
                .collect(Collectors.groupingBy(Workout::getType, Collectors.counting()));
        
        result.put("Общее количество тренировок", allWorkouts.size());
        result.put("Общее количество участников", totalParticipants);
        result.put("Средняя заполняемость (%)", averageOccupancy);
        result.put("Активных абонементов", activeMemberships);
        result.put("Выручка от тренировок", totalRevenueFromWorkouts);
        result.put("Выручка от абонементов", totalRevenueFromMemberships);
        result.put("Популярность типов тренировок", workoutTypeCount);
        
        return result;
    }
    
    // Добавляем недостающий метод
    public Map<String, Double> predictNextMonthPerformance(List<Workout> historicalWorkouts) {
        Map<String, Double> predictions = new HashMap<>();
        
        if (historicalWorkouts == null || historicalWorkouts.isEmpty()) {
            predictions.put("Прогноз посещаемости", 0.0);
            predictions.put("Прогноз выручки", 0.0);
            predictions.put("Прогноз средней заполняемости (%)", 0.0);
            return predictions;
        }
        
        // Простой прогноз на основе средних значений
        double avgParticipants = historicalWorkouts.stream()
                .mapToDouble(w -> w.getParticipants().size())
                .average()
                .orElse(0);
        
        double avgRevenue = historicalWorkouts.stream()
                .mapToDouble(Workout::calculateRevenue)
                .average()
                .orElse(0);
        
        double avgOccupancy = historicalWorkouts.stream()
                .mapToDouble(Workout::calculateOccupancyRate)
                .average()
                .orElse(0);
        
        // Прогноз на следующий месяц (предполагаем 30 тренировок)
        int predictedWorkouts = 30;
        predictions.put("Прогноз посещаемости", avgParticipants * predictedWorkouts);
        predictions.put("Прогноз выручки", avgRevenue * predictedWorkouts);
        predictions.put("Прогноз средней заполняемости (%)", avgOccupancy);
        
        return predictions;
    }
    
    // Добавляем метод оптимизации расписания (если нужен)
    public List<Workout> optimizeSchedule(List<Workout> workouts, 
                                         int maxTotalParticipants,
                                         double maxTotalRevenue) {
        if (workouts == null || workouts.isEmpty()) {
            return List.of();
        }
        
        // Упрощенный алгоритм для максимизации прибыли
        return workouts.stream()
                .sorted((w1, w2) -> Double.compare(w2.getPrice(), w1.getPrice()))
                .limit(maxTotalParticipants)
                .collect(Collectors.toList());
    }
}