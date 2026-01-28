package com.gymsystem.domain.service;

import com.gymsystem.domain.model.*;
import com.gymsystem.domain.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GymService {
    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final MembershipRepository membershipRepository;
    private final AnalysisService analysisService;
    private User currentUser;
    
    public GymService() {
        this.userRepository = new UserRepository();
        this.workoutRepository = new WorkoutRepository();
        this.membershipRepository = new MembershipRepository();
        this.analysisService = new AnalysisService();
        initializeTestData();
    }
    
    private void initializeTestData() {
        if (userRepository.count() == 0) {
            createTestData();
        }
    }
    
    private void createTestData() {
        // Создание администратора
        Admin admin = new Admin(1L, "admin", "admin123", "admin@gym.com", 
                               "Алексей", "Иванов");
        userRepository.save(admin);
        
        // Создание тренеров
        Trainer trainer1 = new Trainer(2L, "trainer1", "trainer123", 
                                      "trainer1@gym.com", "Иван", "Петров",
                                      "Фитнес", 5);
        Trainer trainer2 = new Trainer(3L, "trainer2", "trainer123", 
                                      "trainer2@gym.com", "Мария", "Сидорова",
                                      "Йога", 3);
        userRepository.save(trainer1);
        userRepository.save(trainer2);
        
        // Создание клиентов
        for (int i = 1; i <= 5; i++) {
            Client client = new Client(
                100L + i,
                "client" + i,
                "client123",
                "client" + i + "@mail.com",
                "Клиент" + i,
                "Фамилия" + i
            );
            Membership membership = new Membership(
                (long) i,
                client,
                i % 2 == 0 ? Membership.MembershipType.MONTHLY : Membership.MembershipType.QUARTERLY
            );
            client.setMembership(membership);
            userRepository.save(client);
            membershipRepository.save(membership);
        }
        
        // Создание зала
        Gym gym = new Gym(1L, "Фитнес-центр 'Сила'", "ул. Спортивная, 10",
                         "+7 (999) 123-45-67", "info@gym.ru", 100,
                         "Тренажерный зал, бассейн, сауна, раздевалки");
        
        // Создание тренировок
        LocalDateTime now = LocalDateTime.now();
        for (int i = 1; i <= 10; i++) {
            Workout workout = new Workout(
                (long) i,
                "Тренировка " + i,
                i % 2 == 0 ? trainer1 : trainer2,
                gym,
                now.plusDays(i).withHour(8 + (i % 8)).withMinute(0),
                now.plusDays(i).withHour(9 + (i % 8)).withMinute(0),
                10 + (i % 5),
                10.0 + (i * 2),
                Workout.WorkoutType.values()[i % Workout.WorkoutType.values().length]
            );
            workout.setDescription("Описание тренировки " + i);
            workoutRepository.save(workout);
        }
    }
    
    public boolean login(String username, String password) {
        Optional<User> userOpt = userRepository.authenticate(username, password);
        if (userOpt.isPresent()) {
            this.currentUser = userOpt.get();
            return true;
        }
        return false;
    }
    
    public void logout() {
        this.currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isClient() {
        return currentUser instanceof Client;
    }
    
    public boolean isTrainer() {
        return currentUser instanceof Trainer;
    }
    
    public boolean isAdmin() {
        return currentUser instanceof Admin;
    }
    
    public List<Workout> getAvailableWorkouts() {
        return workoutRepository.findAvailableWorkouts();
    }
    
    public List<Workout> getUpcomingWorkouts() {
        return workoutRepository.findUpcomingWorkouts();
    }
    
    public List<Workout> getWorkoutsForCurrentUser() {
        if (currentUser instanceof Client) {
            return ((Client) currentUser).getBookedWorkouts();
        } else if (currentUser instanceof Trainer) {
            return workoutRepository.findByTrainer(currentUser.getId());
        }
        return workoutRepository.findAll();
    }
    
    public boolean bookWorkout(Long workoutId) {
        if (!isClient()) {
            return false;
        }
        
        Client client = (Client) currentUser;
        Optional<Workout> workoutOpt = workoutRepository.findById(workoutId);
        
        if (workoutOpt.isEmpty()) {
            return false;
        }
        
        Workout workout = workoutOpt.get();
        
        // Проверка абонемента
        if (client.getMembership() == null || !client.getMembership().isValid()) {
            return false;
        }
        
        // Проверка доступности мест
        if (!workout.hasAvailableSlots()) {
            return false;
        }
        
        // Использование занятия из абонемента
        if (!client.getMembership().useWorkout()) {
            return false;
        }
        
        // Бронирование
        if (client.bookWorkout(workout)) {
            workoutRepository.save(workout);
            userRepository.save(client);
            membershipRepository.save(client.getMembership());
            return true;
        }
        
        return false;
    }
    
    public boolean cancelBooking(Long workoutId) {
        if (!isClient()) {
            return false;
        }
        
        Client client = (Client) currentUser;
        Optional<Workout> workoutOpt = workoutRepository.findById(workoutId);
        
        if (workoutOpt.isEmpty()) {
            return false;
        }
        
        Workout workout = workoutOpt.get();
        
        if (client.cancelWorkout(workout)) {
            // Возврат занятия в абонемент
            client.getMembership().addWorkouts(1);
            
            workoutRepository.save(workout);
            userRepository.save(client);
            membershipRepository.save(client.getMembership());
            return true;
        }
        
        return false;
    }
    
    public Workout createWorkout(String name, String description, Trainer trainer,
                                LocalDateTime startTime, LocalDateTime endTime,
                                int maxParticipants, double price, Workout.WorkoutType type) {
        Gym gym = new Gym(1L, "Фитнес-центр 'Сила'", "ул. Спортивная, 10");
        
        Workout workout = new Workout(
            null, name, trainer, gym,
            startTime, endTime,
            maxParticipants, price, type
        );
        workout.setDescription(description);
        
        return workoutRepository.save(workout);
    }
    
    public Map<String, Double> analyzeTrainerPerformance(Long trainerId) {
        List<Workout> workouts = workoutRepository.findByTrainer(trainerId);
        return analysisService.analyzeTrainerPerformance(workouts);
    }
    
    public Map<String, List<Client>> clusterClients() {
        List<Client> clients = userRepository.findByRole("CLIENT").stream()
                .map(user -> (Client) user)
                .toList();
        return analysisService.clusterClientsByActivity(clients);
    }
    
    public void registerClient(String username, String password, String email,
                              String firstName, String lastName) {
        Client client = new Client(
            null, username, password, email, firstName, lastName
        );
        Membership membership = new Membership(
            null, client, Membership.MembershipType.MONTHLY
        );
        client.setMembership(membership);
        
        userRepository.save(client);
        membershipRepository.save(membership);
    }
    
    public Trainer registerTrainer(String username, String password, String email,
                                  String firstName, String lastName,
                                  String specialization, int experienceYears) {
        Trainer trainer = new Trainer(
            null, username, password, email, firstName, lastName,
            specialization, experienceYears
        );
        userRepository.save(trainer);
        return trainer;
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<Workout> getAllWorkouts() {
        return workoutRepository.findAll();
    }
    
    public List<Membership> getAllMemberships() {
        return membershipRepository.findAll();
    }
    
    public boolean deleteUser(Long userId) {
        return userRepository.delete(userId);
    }
    
    public boolean deleteWorkout(Long workoutId) {
        return workoutRepository.delete(workoutId);
    }
}