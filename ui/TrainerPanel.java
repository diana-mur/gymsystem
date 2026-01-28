package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import com.gymsystem.domain.model.*;
import com.gymsystem.util.DateUtil;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class TrainerPanel extends JPanel {
    private final MainFrame mainFrame;
    private final GymService gymService;
    
    private JTable scheduleTable;
    private DefaultTableModel scheduleModel;
    private JTextArea statisticsArea;
    private JLabel welcomeLabel;
    
    public TrainerPanel(MainFrame mainFrame, GymService gymService) {
        this.mainFrame = mainFrame;
        this.gymService = gymService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Верхняя панель
        JPanel topPanel = createTopPanel();
        
        // Основная панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Вкладка с расписанием
        JPanel schedulePanel = createSchedulePanel();
        tabbedPane.addTab("Мое расписание", schedulePanel);
        
        // Вкладка со статистикой
        JPanel statsPanel = createStatisticsPanel();
        tabbedPane.addTab("Статистика", statsPanel);
        
        // Вкладка с созданием тренировок
        JPanel createWorkoutPanel = createWorkoutPanel();
        tabbedPane.addTab("Создать тренировку", createWorkoutPanel);
        
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> refreshData());
        
        JButton logoutButton = new JButton("Выйти");
        logoutButton.addActionListener(e -> {
            gymService.logout();
            mainFrame.showPanel("LOGIN");
        });
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);
        
        panel.add(welcomeLabel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        scheduleModel = new DefaultTableModel(
            new Object[]{"ID", "Название", "Дата и время", "Тип", "Участники", 
                        "Цена", "Выручка", "Действия"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Только кнопка действий редактируема
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 7) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };
        
        scheduleTable = new JTable(scheduleModel);
        scheduleTable.setRowHeight(30);
        scheduleTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        scheduleTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> periodFilter = new JComboBox<>(new String[]{"Все", "Сегодня", 
                                                                     "Эта неделя", "Следующие 7 дней"});
        JButton filterButton = new JButton("Фильтровать");
        filterButton.addActionListener(e -> applyScheduleFilter((String) periodFilter.getSelectedItem()));
        
        filterPanel.add(new JLabel("Период:"));
        filterPanel.add(periodFilter);
        filterPanel.add(filterButton);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        statisticsArea = new JTextArea(20, 60);
        statisticsArea.setEditable(false);
        statisticsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statisticsArea.setTabSize(4);
        
        JScrollPane scrollPane = new JScrollPane(statisticsArea);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton updateStatsButton = new JButton("Обновить статистику");
        updateStatsButton.addActionListener(e -> updateStatistics());
        
        JButton exportStatsButton = new JButton("Экспорт в файл");
        exportStatsButton.addActionListener(e -> exportStatistics());
        
        buttonPanel.add(updateStatsButton);
        buttonPanel.add(exportStatsButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createWorkoutPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Название тренировки
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Название*:"), gbc);
        
        JTextField nameField = new JTextField(30);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        // Описание
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Описание:"), gbc);
        
        JTextArea descriptionArea = new JTextArea(3, 30);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descriptionArea), gbc);
        
        // Тип тренировки
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Тип*:"), gbc);
        
        JComboBox<Workout.WorkoutType> typeCombo = new JComboBox<>(Workout.WorkoutType.values());
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);
        
        // Дата
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Дата*:"), gbc);
        
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy"));
        gbc.gridx = 1;
        panel.add(dateSpinner, gbc);
        
        // Время начала
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Время начала*:"), gbc);
        
        JSpinner startTimeSpinner = new JSpinner(new SpinnerDateModel());
        startTimeSpinner.setEditor(new JSpinner.DateEditor(startTimeSpinner, "HH:mm"));
        gbc.gridx = 1;
        panel.add(startTimeSpinner, gbc);
        
        // Время окончания
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Время окончания*:"), gbc);
        
        JSpinner endTimeSpinner = new JSpinner(new SpinnerDateModel());
        endTimeSpinner.setEditor(new JSpinner.DateEditor(endTimeSpinner, "HH:mm"));
        gbc.gridx = 1;
        panel.add(endTimeSpinner, gbc);
        
        // Максимальное количество участников
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Макс. участников*:"), gbc);
        
        JSpinner maxParticipantsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
        gbc.gridx = 1;
        panel.add(maxParticipantsSpinner, gbc);
        
        // Цена
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Цена*:"), gbc);
        
        JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(10.0, 0.0, 1000.0, 10.0));
        gbc.gridx = 1;
        panel.add(priceSpinner, gbc);
        
        // Кнопка создания
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton createButton = new JButton("Создать тренировку");
        createButton.addActionListener(e -> {
            createWorkout(nameField, descriptionArea, typeCombo, 
                         dateSpinner, startTimeSpinner, endTimeSpinner,
                         maxParticipantsSpinner, priceSpinner);
        });
        
        buttonPanel.add(createButton);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        return panel;
    }
    
    private void applyScheduleFilter(String period) {
        // Фильтрация расписания по периоду
        refreshData();
    }
    
    private void updateStatistics() {
        Trainer trainer = (Trainer) gymService.getCurrentUser();
        Map<String, Double> stats = gymService.analyzeTrainerPerformance(trainer.getId());
        
        StringBuilder statsText = new StringBuilder();
        statsText.append("СТАТИСТИКА ТРЕНЕРА\n");
        statsText.append("=================\n\n");
        statsText.append("Имя: ").append(trainer.getFullName()).append("\n");
        statsText.append("Специализация: ").append(trainer.getSpecialization()).append("\n");
        statsText.append("Опыт: ").append(trainer.getExperienceYears()).append(" лет\n");
        statsText.append("Рейтинг: ").append(String.format("%.1f/5.0", trainer.getRating())).append("\n\n");
        
        statsText.append("ПРОИЗВОДИТЕЛЬНОСТЬ\n");
        statsText.append("==================\n");
        
        for (Map.Entry<String, Double> entry : stats.entrySet()) {
            String key = entry.getKey();
            double value = entry.getValue();
            
            if (key.contains("%")) {
                statsText.append(String.format("%-25s: %8.2f%%\n", key, value));
            } else if (key.contains("выручка") || key.contains("Цена")) {
                statsText.append(String.format("%-25s: %8.2f руб.\n", key, value));
            } else {
                statsText.append(String.format("%-25s: %8.2f\n", key, value));
            }
        }
        
        // Дополнительная статистика
        List<Workout> workouts = gymService.getWorkoutsForCurrentUser();
        int upcomingWorkouts = (int) workouts.stream()
                .filter(w -> w.getStartTime().isAfter(LocalDateTime.now()))
                .count();
        
        int pastWorkouts = workouts.size() - upcomingWorkouts;
        
        statsText.append("\nОБЩАЯ СТАТИСТИКА\n");
        statsText.append("================\n");
        statsText.append(String.format("%-25s: %8d\n", "Всего тренировок", workouts.size()));
        statsText.append(String.format("%-25s: %8d\n", "Предстоящих тренировок", upcomingWorkouts));
        statsText.append(String.format("%-25s: %8d\n", "Проведенных тренировок", pastWorkouts));
        
        statisticsArea.setText(statsText.toString());
    }
    
    private void exportStatistics() {
        String stats = statisticsArea.getText();
        if (stats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для экспорта!", 
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("trainer_stats_" + 
                           java.time.LocalDate.now() + ".txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                writer.write(stats);
                JOptionPane.showMessageDialog(this, "Статистика экспортирована в файл: " + 
                                            file.getAbsolutePath(),
                                            "Успех", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка при экспорте: " + e.getMessage(),
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void createWorkout(JTextField nameField, JTextArea descriptionArea,
                              JComboBox<Workout.WorkoutType> typeCombo,
                              JSpinner dateSpinner, JSpinner startTimeSpinner,
                              JSpinner endTimeSpinner, JSpinner maxParticipantsSpinner,
                              JSpinner priceSpinner) {
        
        // Валидация
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите название тренировки!",
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            java.util.Date startTime = (java.util.Date) startTimeSpinner.getValue();
            java.util.Date endTime = (java.util.Date) endTimeSpinner.getValue();
            
            LocalDateTime startDateTime = LocalDateTime.of(
                date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                startTime.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime()
            );
            
            LocalDateTime endDateTime = LocalDateTime.of(
                date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                endTime.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime()
            );
            
            if (endDateTime.isBefore(startDateTime) || endDateTime.equals(startDateTime)) {
                JOptionPane.showMessageDialog(this, "Время окончания должно быть позже времени начала!",
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Создание тренировки
            Workout workout = gymService.createWorkout(
                nameField.getText().trim(),
                descriptionArea.getText().trim(),
                (Trainer) gymService.getCurrentUser(),
                startDateTime,
                endDateTime,
                (Integer) maxParticipantsSpinner.getValue(),
                (Double) priceSpinner.getValue(),
                (Workout.WorkoutType) typeCombo.getSelectedItem()
            );
            
            if (workout != null) {
                JOptionPane.showMessageDialog(this, "Тренировка успешно создана!",
                                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
                
                // Очистка полей
                nameField.setText("");
                descriptionArea.setText("");
                typeCombo.setSelectedIndex(0);
                dateSpinner.setValue(new java.util.Date());
                startTimeSpinner.setValue(new java.util.Date());
                endTimeSpinner.setValue(new java.util.Date());
                maxParticipantsSpinner.setValue(10);
                priceSpinner.setValue(10.0);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка при создании тренировки: " + e.getMessage(),
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void refreshData() {
        // Обновление приветствия
        Trainer trainer = (Trainer) gymService.getCurrentUser();
        welcomeLabel.setText("Тренер: " + trainer.getFullName() + 
                           " (" + trainer.getSpecialization() + ")");
        
        // Обновление расписания
        scheduleModel.setRowCount(0);
        List<Workout> workouts = gymService.getWorkoutsForCurrentUser();
        
        for (Workout workout : workouts) {
            scheduleModel.addRow(new Object[]{
                workout.getId(),
                workout.getName(),
                DateUtil.formatDateTime(workout.getStartTime()),
                workout.getType().getDisplayName(),
                workout.getParticipants().size() + "/" + workout.getMaxParticipants(),
                String.format("%.2f руб.", workout.getPrice()),
                String.format("%.2f руб.", workout.calculateRevenue()),
                "Просмотр"
            });
        }
        
        // Обновление статистики
        updateStatistics();
    }
    
    // Классы для кнопок в таблице (аналогично ClientPanel)
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setBackground(new Color(0, 102, 204));
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setFocusPainted(false);
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> {
                fireEditingStopped();
                viewWorkoutDetails();
            });
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            button.setText((value == null) ? "" : value.toString());
            return button;
        }
        
        public Object getCellEditorValue() {
            return button.getText();
        }
        
        private void viewWorkoutDetails() {
            int row = scheduleTable.getEditingRow();
            if (row >= 0) {
                Long workoutId = (Long) scheduleModel.getValueAt(row, 0);
                JOptionPane.showMessageDialog(TrainerPanel.this,
                    "Детали тренировки ID: " + workoutId + "\n" +
                    "Для просмотра участников необходимо реализовать дополнительный функционал.",
                    "Детали тренировки", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}