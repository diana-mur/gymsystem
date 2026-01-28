package com.gymsystem.domain.service;

import com.gymsystem.util.FileStorage;
import com.gymsystem.domain.repository.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DataPersistenceService {
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MembershipRepository membershipRepository;
    
    public DataPersistenceService() {
        this.userRepository = new UserRepository();
        this.workoutRepository = new WorkoutRepository();
        this.membershipRepository = new MembershipRepository();
    }
    
    public void backupAllData() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        
        Map<String, Object> backup = Map.of(
            "timestamp", timestamp,
            "users", userRepository.findAll(),
            "workouts", workoutRepository.findAll(),
            "memberships", membershipRepository.findAll(),
            "backup_type", "full"
        );
        
        String filename = "backup_" + timestamp + ".dat";
        FileStorage.saveToFile(filename, backup);
    }
    
    public void exportUsersToCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Username,Email,First Name,Last Name,Role,Registration Date,Active\n");
        
        userRepository.findAll().forEach(user -> {
            csv.append(String.format("%d,%s,%s,%s,%s,%s,%s,%s\n",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getUserRole(),
                user.getRegistrationDate(),
                user.isActive()
            ));
        });
        
        String filename = "export_users_" + 
                         LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                         ".csv";
        FileStorage.saveTextToFile(filename, csv.toString());
    }
    
    public void exportWorkoutsToCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Description,Trainer ID,Trainer Name,Start Time,End Time,Max Participants,Current Participants,Price,Type\n");
        
        workoutRepository.findAll().forEach(workout -> {
            csv.append(String.format("%d,%s,%s,%d,%s,%s,%s,%d,%d,%.2f,%s\n",
                workout.getId(),
                workout.getName(),
                workout.getDescription() != null ? workout.getDescription().replace(",", ";") : "",
                workout.getTrainer().getId(),
                workout.getTrainer().getFullName(),
                workout.getStartTime(),
                workout.getEndTime(),
                workout.getMaxParticipants(),
                workout.getParticipants().size(),
                workout.getPrice(),
                workout.getType().name()
            ));
        });
        
        String filename = "export_workouts_" + 
                         LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                         ".csv";
        FileStorage.saveTextToFile(filename, csv.toString());
    }
    
    public void exportMembershipsToCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Client ID,Client Name,Type,Start Date,End Date,Price,Remaining Workouts,Is Valid\n");
        
        membershipRepository.findAll().forEach(membership -> {
            csv.append(String.format("%d,%d,%s,%s,%s,%s,%.2f,%d,%s\n",
                membership.getId(),
                membership.getClient().getId(),
                membership.getClient().getFullName(),
                membership.getType().name(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getPrice(),
                membership.getRemainingWorkouts(),
                membership.isValid()
            ));
        });
        
        String filename = "export_memberships_" + 
                         LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                         ".csv";
        FileStorage.saveTextToFile(filename, csv.toString());
    }
    
    public void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Отчет фитнес-центра\n");
        report.append("===================\n");
        report.append("Дата генерации: ").append(LocalDateTime.now()).append("\n\n");
        
        // Статистика пользователей
        report.append("Статистика пользователей:\n");
        report.append("- Всего пользователей: ").append(userRepository.count()).append("\n");
        report.append("- Клиентов: ").append(userRepository.findByRole("CLIENT").size()).append("\n");
        report.append("- Тренеров: ").append(userRepository.findByRole("TRAINER").size()).append("\n");
        report.append("- Администраторов: ").append(userRepository.findByRole("ADMIN").size()).append("\n");
        report.append("- Активных пользователей: ").append(userRepository.findActiveUsers().size()).append("\n\n");
        
        // Статистика тренировок
        report.append("Статистика тренировок:\n");
        report.append("- Всего тренировок: ").append(workoutRepository.count()).append("\n");
        report.append("- Предстоящих тренировок: ").append(workoutRepository.findUpcomingWorkouts().size()).append("\n");
        report.append("- Прошедших тренировок: ").append(workoutRepository.findPastWorkouts().size()).append("\n");
        report.append("- Доступных тренировок: ").append(workoutRepository.findAvailableWorkouts().size()).append("\n\n");
        
        // Статистика абонементов
        report.append("Статистика абонементов:\n");
        report.append("- Всего абонементов: ").append(membershipRepository.count()).append("\n");
        report.append("- Активных абонементов: ").append(membershipRepository.findActiveMemberships().size()).append("\n");
        report.append("- Истекающих в течение месяца: ").append(membershipRepository.findExpiringMemberships(30).size()).append("\n\n");
        
        String filename = "report_" + 
                         LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                         ".txt";
        FileStorage.saveTextToFile(filename, report.toString());
    }
}