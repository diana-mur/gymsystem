package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import com.gymsystem.domain.model.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AnalysisPanel extends JPanel {
    private final GymService gymService;
    
    private JTextArea analysisArea;
    private JComboBox<String> analysisTypeCombo;
    private JButton analyzeButton;
    private JButton exportButton;
    
    public AnalysisPanel(GymService gymService) {
        this.gymService = gymService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Панель управления
        JPanel controlPanel = createControlPanel();
        
        // Область результатов
        analysisArea = new JTextArea(20, 60);
        analysisArea.setEditable(false);
        analysisArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        analysisArea.setTabSize(4);
        
        JScrollPane scrollPane = new JScrollPane(analysisArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Результаты анализа"));
        
        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Тип анализа:"), gbc);
        
        analysisTypeCombo = new JComboBox<>(new String[]{
            "Кластеризация клиентов по активности",
            "Анализ эффективности тренеров",
            "Анализ производительности зала",
            "Прогноз на следующий месяц",
            "Оптимизация расписания"
        });
        gbc.gridx = 1;
        panel.add(analysisTypeCombo, gbc);
        
        analyzeButton = new JButton("Выполнить анализ");
        analyzeButton.addActionListener(e -> performAnalysis());
        gbc.gridx = 2;
        panel.add(analyzeButton, gbc);
        
        exportButton = new JButton("Экспорт результатов");
        exportButton.addActionListener(e -> exportResults());
        gbc.gridx = 3;
        panel.add(exportButton, gbc);
        
        return panel;
    }
    
    private void performAnalysis() {
        String selectedAnalysis = (String) analysisTypeCombo.getSelectedItem();
        StringBuilder result = new StringBuilder();
        
        switch (selectedAnalysis) {
            case "Кластеризация клиентов по активности":
                performClientClusteringAnalysis(result);
                break;
                
            case "Анализ эффективности тренеров":
                performTrainerEffectivenessAnalysis(result);
                break;
                
            case "Анализ производительности зала":
                performGymPerformanceAnalysis(result);
                break;
                
            case "Прогноз на следующий месяц":
                performNextMonthPrediction(result);
                break;
                
            case "Оптимизация расписания":
                performScheduleOptimization(result);
                break;
        }
        
        analysisArea.setText(result.toString());
    }
    
    private void performClientClusteringAnalysis(StringBuilder result) {
        result.append("КЛАСТЕРИЗАЦИЯ КЛИЕНТОВ ПО АКТИВНОСТИ\n");
        result.append("====================================\n\n");
        
        Map<String, List<Client>> clusters = gymService.clusterClients();
        
        for (Map.Entry<String, List<Client>> entry : clusters.entrySet()) {
            String clusterName = entry.getKey();
            List<Client> clients = entry.getValue();
            
            result.append(clusterName).append(" (").append(clients.size()).append(" клиентов):\n");
            result.append("-".repeat(50)).append("\n");
            
            for (Client client : clients) {
                result.append(String.format("  %-20s %-15s Посещений: %3d  Оценка: %5.1f\n",
                    client.getFullName(),
                    client.getMembership() != null ? client.getMembership().getType().name() : "Нет",
                    client.getTotalWorkoutsAttended(),
                    client.getFitnessScore()));
            }
            result.append("\n");
        }
        
        // Статистика
        result.append("СТАТИСТИКА ПО КЛАСТЕРАМ:\n");
        result.append("-".repeat(50)).append("\n");
        
        int totalClients = clusters.values().stream().mapToInt(List::size).sum();
        for (Map.Entry<String, List<Client>> entry : clusters.entrySet()) {
            double percentage = (double) entry.getValue().size() / totalClients * 100;
            result.append(String.format("%-15s: %3d клиентов (%5.1f%%)\n",
                entry.getKey(), entry.getValue().size(), percentage));
        }
    }
    
    private void performTrainerEffectivenessAnalysis(StringBuilder result) {
        result.append("АНАЛИЗ ЭФФЕКТИВНОСТИ ТРЕНЕРОВ\n");
        result.append("=============================\n\n");
        
        List<User> trainers = gymService.getAllUsers().stream()
                .filter(u -> u.getUserRole().equals("TRAINER"))
                .toList();
        
        if (trainers.isEmpty()) {
            result.append("Тренеры не найдены.\n");
            return;
        }
        
        for (User user : trainers) {
            Trainer trainer = (Trainer) user;
            Map<String, Double> stats = gymService.analyzeTrainerPerformance(trainer.getId());
            
            result.append("Тренер: ").append(trainer.getFullName()).append("\n");
            result.append("Специализация: ").append(trainer.getSpecialization()).append("\n");
            result.append("Опыт: ").append(trainer.getExperienceYears()).append(" лет\n");
            result.append("Рейтинг: ").append(String.format("%.1f/5.0", trainer.getRating())).append("\n");
            result.append("-".repeat(50)).append("\n");
            
            for (Map.Entry<String, Double> entry : stats.entrySet()) {
                String key = entry.getKey();
                double value = entry.getValue();
                
                if (key.contains("%")) {
                    result.append(String.format("  %-25s: %8.2f%%\n", key, value));
                } else if (key.contains("выручка")) {
                    result.append(String.format("  %-25s: %8.2f руб.\n", key, value));
                } else {
                    result.append(String.format("  %-25s: %8.2f\n", key, value));
                }
            }
            result.append("\n");
        }
    }
    
    private void performGymPerformanceAnalysis(StringBuilder result) {
        result.append("АНАЛИЗ ПРОИЗВОДИТЕЛЬНОСТИ ЗАЛА\n");
        result.append("==============================\n\n");
        
        // Используем BookingService для получения статистики
        com.gymsystem.domain.service.BookingService bookingService = 
            new com.gymsystem.domain.service.BookingService();
        
        double totalRevenue = bookingService.calculateTotalRevenue();
        int totalBookings = bookingService.getTotalBookings();
        double avgOccupancy = bookingService.getAverageOccupancyRate();
        
        result.append("ОБЩАЯ СТАТИСТИКА:\n");
        result.append("-".repeat(50)).append("\n");
        result.append(String.format("Общая выручка:             %12.2f руб.\n", totalRevenue));
        result.append(String.format("Всего бронирований:        %12d\n", totalBookings));
        result.append(String.format("Средняя заполняемость:     %12.2f%%\n", avgOccupancy));
        
        // Статистика по типам тренировок
        result.append("\nСТАТИСТИКА ПО ТИПАМ ТРЕНИРОВОК:\n");
        result.append("-".repeat(50)).append("\n");
        
        List<Workout> workouts = gymService.getAllWorkouts();
        Map<Workout.WorkoutType, Long> typeCount = workouts.stream()
                .collect(java.util.stream.Collectors.groupingBy(Workout::getType, 
                         java.util.stream.Collectors.counting()));
        
        for (Map.Entry<Workout.WorkoutType, Long> entry : typeCount.entrySet()) {
            long count = entry.getValue();
            double percentage = (double) count / workouts.size() * 100;
            result.append(String.format("%-15s: %3d тренировок (%5.1f%%)\n",
                entry.getKey().getDisplayName(), count, percentage));
        }
    }
    
    private void performNextMonthPrediction(StringBuilder result) {
        result.append("ПРОГНОЗ НА СЛЕДУЮЩИЙ МЕСЯЦ\n");
        result.append("===========================\n\n");
        
        com.gymsystem.domain.service.AnalysisService analysisService = 
            new com.gymsystem.domain.service.AnalysisService();
        
        List<Workout> pastWorkouts = gymService.getAllWorkouts().stream()
                .filter(w -> w.getStartTime().isBefore(java.time.LocalDateTime.now()))
                .toList();
        
        if (pastWorkouts.isEmpty()) {
            result.append("Недостаточно данных для прогноза.\n");
            return;
        }
        
        Map<String, Double> predictions = analysisService.predictNextMonthPerformance(pastWorkouts);
        
        result.append("ОСНОВАНЫ НА ДАННЫХ ЗА ПОСЛЕДНИЙ ПЕРИОД:\n");
        result.append("-".repeat(50)).append("\n");
        result.append(String.format("Всего тренировок:          %12d\n", pastWorkouts.size()));
        
        double avgParticipants = pastWorkouts.stream()
                .mapToDouble(w -> w.getParticipants().size())
                .average()
                .orElse(0);
        
        result.append(String.format("Среднее количество участников: %8.2f\n", avgParticipants));
        
        result.append("\nПРОГНОЗ НА СЛЕДУЮЩИЙ МЕСЯЦ (30 ДНЕЙ):\n");
        result.append("-".repeat(50)).append("\n");
        
        for (Map.Entry<String, Double> entry : predictions.entrySet()) {
            String key = entry.getKey();
            double value = entry.getValue();
            
            if (key.contains("посещаемости")) {
                result.append(String.format("%-25s: %8.0f человек\n", key, value));
            } else if (key.contains("выручки")) {
                result.append(String.format("%-25s: %8.2f руб.\n", key, value));
            } else if (key.contains("заполняемости")) {
                result.append(String.format("%-25s: %8.2f%%\n", key, value));
            }
        }
        
        // Рекомендации
        result.append("\nРЕКОМЕНДАЦИИ:\n");
        result.append("-".repeat(50)).append("\n");
        
        if (predictions.getOrDefault("Прогноз средней заполняемости (%)", 0.0) < 60) {
            result.append("1. Рассмотрите возможность снижения цен или проведения акций\n");
            result.append("2. Увеличьте маркетинговую активность\n");
            result.append("3. Введите новые типы тренировок\n");
        } else if (predictions.get("Прогноз средней заполняемости (%)") > 85) {
            result.append("1. Рассмотрите возможность увеличения количества тренировок\n");
            result.append("2. Добавьте дополнительные временные слоты\n");
            result.append("3. Увеличьте максимальное количество участников в группах\n");
        } else {
            result.append("1. Поддерживайте текущую стратегию\n");
            result.append("2. Продолжайте мониторинг показателей\n");
        }
    }
    
    private void performScheduleOptimization(StringBuilder result) {
        result.append("ОПТИМИЗАЦИЯ РАСПИСАНИЯ\n");
        result.append("=====================\n\n");
        
        List<Workout> upcomingWorkouts = gymService.getUpcomingWorkouts();
        
        if (upcomingWorkouts.isEmpty()) {
            result.append("Нет предстоящих тренировок для оптимизации.\n");
            return;
        }
        
        result.append("ТЕКУЩЕЕ РАСПИСАНИЕ:\n");
        result.append("-".repeat(80)).append("\n");
        result.append(String.format("%-4s %-20s %-15s %-12s %-8s %-8s\n",
            "ID", "Название", "Тренер", "Время", "Участники", "Цена"));
        result.append("-".repeat(80)).append("\n");
        
        double totalRevenue = 0;
        int totalParticipants = 0;
        
        for (Workout workout : upcomingWorkouts) {
            int participants = workout.getParticipants().size();
            double revenue = workout.calculateRevenue();
            
            result.append(String.format("%-4d %-20s %-15s %-12s %3d/%-4d %8.2f\n",
                workout.getId(),
                workout.getName().length() > 20 ? workout.getName().substring(0, 17) + "..." : workout.getName(),
                workout.getTrainer().getLastName(),
                workout.getStartTime().toLocalTime().toString(),
                participants,
                workout.getMaxParticipants(),
                revenue));
            
            totalRevenue += revenue;
            totalParticipants += participants;
        }
        
        result.append("-".repeat(80)).append("\n");
        result.append(String.format("ИТОГО: %52d участников %12.2f руб.\n\n", 
            totalParticipants, totalRevenue));
        
        // Анализ заполняемости
        result.append("АНАЛИЗ ЗАПОЛНЯЕМОСТИ:\n");
        result.append("-".repeat(50)).append("\n");
        
        long lowOccupancy = upcomingWorkouts.stream()
                .filter(w -> w.calculateOccupancyRate() < 50)
                .count();
        
        long mediumOccupancy = upcomingWorkouts.stream()
                .filter(w -> w.calculateOccupancyRate() >= 50 && w.calculateOccupancyRate() < 80)
                .count();
        
        long highOccupancy = upcomingWorkouts.stream()
                .filter(w -> w.calculateOccupancyRate() >= 80)
                .count();
        
        result.append(String.format("Низкая заполняемость (<50%%):    %3d тренировок\n", lowOccupancy));
        result.append(String.format("Средняя заполняемость (50-80%%): %3d тренировок\n", mediumOccupancy));
        result.append(String.format("Высокая заполняемость (>80%%):   %3d тренировок\n", highOccupancy));
        
        // Рекомендации по оптимизации
        result.append("\nРЕКОМЕНДАЦИИ ПО ОПТИМИЗАЦИИ:\n");
        result.append("-".repeat(50)).append("\n");
        
        if (lowOccupancy > 0) {
            result.append("1. Рассмотрите возможность объединения групп с низкой заполняемостью\n");
            result.append("2. Предложите скидки на малопопулярные временные слоты\n");
            result.append("3. Пересмотрите расписание тренеров\n");
        }
        
        if (highOccupancy > 0) {
            result.append("4. Добавьте дополнительные группы на популярные временные слоты\n");
            result.append("5. Рассмотрите возможность увеличения размера групп\n");
        }
        
        result.append("6. Сбалансируйте расписание между утренними и вечерними часами\n");
    }
    
    private void exportResults() {
        String results = analysisArea.getText();
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет результатов для экспорта!", 
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        String selectedAnalysis = (String) analysisTypeCombo.getSelectedItem();
        fileChooser.setSelectedFile(new java.io.File(
            selectedAnalysis.replace(" ", "_").toLowerCase() + "_" + 
            java.time.LocalDate.now() + ".txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                writer.write(results);
                JOptionPane.showMessageDialog(this, "Результаты экспортированы в файл: " + 
                                            file.getAbsolutePath(),
                                            "Успех", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка при экспорте: " + e.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}