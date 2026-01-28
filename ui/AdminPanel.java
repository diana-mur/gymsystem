package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import com.gymsystem.domain.service.DataPersistenceService;
import com.gymsystem.domain.model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {
    private final MainFrame mainFrame;
    private final GymService gymService;
    private final DataPersistenceService dataService;
    
    private JTabbedPane tabbedPane;
    private JTable usersTable;
    private JTable workoutsTable;
    private JTable membershipsTable;
    private DefaultTableModel usersModel;
    private DefaultTableModel workoutsModel;
    private DefaultTableModel membershipsModel;
    private JTextArea systemInfoArea;
    
    public AdminPanel(MainFrame mainFrame, GymService gymService) {
        this.mainFrame = mainFrame;
        this.gymService = gymService;
        this.dataService = new DataPersistenceService();
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Верхняя панель
        JPanel topPanel = createTopPanel();
        
        // Основная панель с вкладками
        tabbedPane = new JTabbedPane();
        
        // Вкладка с пользователями
        JPanel usersPanel = createUsersPanel();
        tabbedPane.addTab("Пользователи", usersPanel);
        
        // Вкладка с тренировками
        JPanel workoutsPanel = createWorkoutsPanel();
        tabbedPane.addTab("Тренировки", workoutsPanel);
        
        // Вкладка с абонементами
        JPanel membershipsPanel = createMembershipsPanel();
        tabbedPane.addTab("Абонементы", membershipsPanel);
        
        // Вкладка с системной информацией
        JPanel systemPanel = createSystemPanel();
        tabbedPane.addTab("Система", systemPanel);
        
        // Вкладка с анализом
        JPanel analysisPanel = createAnalysisPanel();
        tabbedPane.addTab("Анализ", analysisPanel);
        
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Панель администратора");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Обновить все");
        refreshButton.addActionListener(e -> refreshAllData());
        
        JButton backupButton = new JButton("Создать резервную копию");
        backupButton.addActionListener(e -> createBackup());
        
        JButton reportButton = new JButton("Создать отчет");
        reportButton.addActionListener(e -> generateReport());
        
        JButton logoutButton = new JButton("Выйти");
        logoutButton.addActionListener(e -> {
            gymService.logout();
            mainFrame.showPanel("LOGIN");
        });
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(backupButton);
        buttonPanel.add(reportButton);
        buttonPanel.add(logoutButton);
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        usersModel = new DefaultTableModel(
            new Object[]{"ID", "Имя пользователя", "Имя", "Фамилия", "Email", "Роль", "Активен"}, 0);
        
        usersTable = new JTable(usersModel);
        usersTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(usersTable);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addUserButton = new JButton("Добавить пользователя");
        addUserButton.addActionListener(e -> showAddUserDialog());
        
        JButton editUserButton = new JButton("Редактировать");
        editUserButton.addActionListener(e -> editSelectedUser());
        
        JButton deleteUserButton = new JButton("Удалить");
        deleteUserButton.addActionListener(e -> deleteSelectedUser());
        
        JButton exportUsersButton = new JButton("Экспорт в CSV");
        exportUsersButton.addActionListener(e -> dataService.exportUsersToCSV());
        
        buttonPanel.add(addUserButton);
        buttonPanel.add(editUserButton);
        buttonPanel.add(deleteUserButton);
        buttonPanel.add(exportUsersButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createWorkoutsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        workoutsModel = new DefaultTableModel(
            new Object[]{"ID", "Название", "Тренер", "Дата и время", "Участники", "Цена", "Тип"}, 0);
        
        workoutsTable = new JTable(workoutsModel);
        workoutsTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(workoutsTable);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addWorkoutButton = new JButton("Добавить тренировку");
        addWorkoutButton.addActionListener(e -> showAddWorkoutDialog());
        
        JButton deleteWorkoutButton = new JButton("Удалить");
        deleteWorkoutButton.addActionListener(e -> deleteSelectedWorkout());
        
        JButton exportWorkoutsButton = new JButton("Экспорт в CSV");
        exportWorkoutsButton.addActionListener(e -> dataService.exportWorkoutsToCSV());
        
        buttonPanel.add(addWorkoutButton);
        buttonPanel.add(deleteWorkoutButton);
        buttonPanel.add(exportWorkoutsButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMembershipsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        membershipsModel = new DefaultTableModel(
            new Object[]{"ID", "Клиент", "Тип", "Начало", "Окончание", "Осталось занятий", "Статус"}, 0);
        
        membershipsTable = new JTable(membershipsModel);
        membershipsTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(membershipsTable);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addMembershipButton = new JButton("Добавить абонемент");
        addMembershipButton.addActionListener(e -> showAddMembershipDialog());
        
        JButton editMembershipButton = new JButton("Редактировать");
        editMembershipButton.addActionListener(e -> editSelectedMembership());
        
        JButton exportMembershipsButton = new JButton("Экспорт в CSV");
        exportMembershipsButton.addActionListener(e -> dataService.exportMembershipsToCSV());
        
        buttonPanel.add(addMembershipButton);
        buttonPanel.add(editMembershipButton);
        buttonPanel.add(exportMembershipsButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSystemPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        systemInfoArea = new JTextArea(20, 60);
        systemInfoArea.setEditable(false);
        systemInfoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(systemInfoArea);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton updateInfoButton = new JButton("Обновить информацию");
        updateInfoButton.addActionListener(e -> updateSystemInfo());
        
        JButton cleanupButton = new JButton("Очистить старые данные");
        cleanupButton.addActionListener(e -> cleanupOldData());
        
        buttonPanel.add(updateInfoButton);
        buttonPanel.add(cleanupButton);
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAnalysisPanel() {
        AnalysisPanel analysisPanel = new AnalysisPanel(gymService);
        return analysisPanel;
    }
    
    private void showAddUserDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Добавить пользователя", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField emailField = new JTextField(20);
        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"CLIENT", "TRAINER", "ADMIN"});
        
        int row = 0;
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Имя пользователя*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Пароль*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Имя*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Фамилия*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        formPanel.add(new JLabel("Роль*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> {
            String role = (String) roleCombo.getSelectedItem();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String email = emailField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Заполните обязательные поля!", 
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            switch (role) {
                case "CLIENT":
                    gymService.registerClient(username, password, email, firstName, lastName);
                    break;
                case "TRAINER":
                    // Запрос специализации и опыта
                    String specialization = JOptionPane.showInputDialog(dialog, 
                        "Специализация тренера:", "Ввод специализации", JOptionPane.QUESTION_MESSAGE);
                    if (specialization == null || specialization.trim().isEmpty()) {
                        specialization = "Фитнес";
                    }
                    
                    String experienceStr = JOptionPane.showInputDialog(dialog,
                        "Опыт работы (лет):", "Ввод опыта", JOptionPane.QUESTION_MESSAGE);
                    int experience = 0;
                    try {
                        experience = Integer.parseInt(experienceStr);
                    } catch (NumberFormatException ex) {
                        // Используем значение по умолчанию
                    }
                    
                    gymService.registerTrainer(username, password, email, firstName, lastName, 
                                              specialization, experience);
                    break;
                case "ADMIN":
                    Admin admin = new Admin(null, username, password, email, firstName, lastName);
                    // Сохранение администратора требует доступа к репозиторию
                    JOptionPane.showMessageDialog(dialog, 
                        "Функция добавления администратора требует дополнительной реализации.",
                        "Информация", JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
            
            JOptionPane.showMessageDialog(dialog, "Пользователь добавлен!", 
                                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshAllData();
        });
        
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void editSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow >= 0) {
            Long userId = (Long) usersModel.getValueAt(selectedRow, 0);
            JOptionPane.showMessageDialog(this, 
                "Редактирование пользователя ID: " + userId + "\n" +
                "Для редактирования требуется дополнительная реализация.",
                "Редактирование", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Выберите пользователя для редактирования!",
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow >= 0) {
            Long userId = (Long) usersModel.getValueAt(selectedRow, 0);
            String username = (String) usersModel.getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить пользователя '" + username + "'?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = gymService.deleteUser(userId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Пользователь удален!", 
                                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить пользователя!", 
                                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите пользователя для удаления!",
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddWorkoutDialog() {
        JOptionPane.showMessageDialog(this, 
            "Для создания тренировок используйте панель тренера или реализуйте дополнительный функционал.",
            "Информация", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deleteSelectedWorkout() {
        int selectedRow = workoutsTable.getSelectedRow();
        if (selectedRow >= 0) {
            Long workoutId = (Long) workoutsModel.getValueAt(selectedRow, 0);
            String workoutName = (String) workoutsModel.getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Вы уверены, что хотите удалить тренировку '" + workoutName + "'?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = gymService.deleteWorkout(workoutId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Тренировка удалена!", 
                                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить тренировку!", 
                                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите тренировку для удаления!",
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddMembershipDialog() {
        JOptionPane.showMessageDialog(this, 
            "Для добавления абонементов требуется дополнительная реализация.",
            "Информация", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void editSelectedMembership() {
        int selectedRow = membershipsTable.getSelectedRow();
        if (selectedRow >= 0) {
            Long membershipId = (Long) membershipsModel.getValueAt(selectedRow, 0);
            JOptionPane.showMessageDialog(this, 
                "Редактирование абонемента ID: " + membershipId + "\n" +
                "Для редактирования требуется дополнительная реализация.",
                "Редактирование", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Выберите абонемент для редактирования!",
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateSystemInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== СИСТЕМНАЯ ИНФОРМАЦИЯ ===\n\n");
        
        info.append("Дата и время: ").append(java.time.LocalDateTime.now()).append("\n\n");
        
        // Информация о пользователях
        List<User> users = gymService.getAllUsers();
        info.append("Пользователи: ").append(users.size()).append("\n");
        info.append("- Клиентов: ").append(users.stream()
                .filter(u -> u.getUserRole().equals("CLIENT")).count()).append("\n");
        info.append("- Тренеров: ").append(users.stream()
                .filter(u -> u.getUserRole().equals("TRAINER")).count()).append("\n");
        info.append("- Администраторов: ").append(users.stream()
                .filter(u -> u.getUserRole().equals("ADMIN")).count()).append("\n\n");
        
        // Информация о тренировках
        List<Workout> workouts = gymService.getAllWorkouts();
        info.append("Тренировки: ").append(workouts.size()).append("\n");
        long upcomingWorkouts = workouts.stream()
                .filter(w -> w.getStartTime().isAfter(java.time.LocalDateTime.now()))
                .count();
        info.append("- Предстоящих: ").append(upcomingWorkouts).append("\n");
        info.append("- Завершенных: ").append(workouts.size() - upcomingWorkouts).append("\n\n");
        
        // Информация об абонементах
        List<Membership> memberships = gymService.getAllMemberships();
        info.append("Абонементы: ").append(memberships.size()).append("\n");
        long activeMemberships = memberships.stream()
                .filter(Membership::isValid)
                .count();
        info.append("- Активных: ").append(activeMemberships).append("\n");
        info.append("- Неактивных: ").append(memberships.size() - activeMemberships).append("\n\n");
        
        // Информация о файлах
        info.append("Файлы данных:\n");
        java.io.File dataDir = new java.io.File("data");
        if (dataDir.exists()) {
            java.io.File[] files = dataDir.listFiles();
            if (files != null) {
                for (java.io.File file : files) {
                    info.append("- ").append(file.getName()).append(" (")
                        .append(file.length()).append(" bytes)\n");
                }
            }
        }
        
        info.append("\nФайлы отчетов:\n");
        java.io.File reportsDir = new java.io.File("reports");
        if (reportsDir.exists()) {
            java.io.File[] files = reportsDir.listFiles();
            if (files != null) {
                for (java.io.File file : files) {
                    info.append("- ").append(file.getName()).append(" (")
                        .append(file.length()).append(" bytes)\n");
                }
            }
        }
        
        systemInfoArea.setText(info.toString());
    }
    
    private void cleanupOldData() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Вы уверены, что хотите очистить старые данные?\n" +
            "Будут удалены завершенные тренировки старше 30 дней.",
            "Подтверждение очистки", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, 
                "Функция очистки данных требует дополнительной реализации.",
                "Информация", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void createBackup() {
        dataService.backupAllData();
        JOptionPane.showMessageDialog(this, "Резервная копия создана успешно!",
                                    "Успех", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void generateReport() {
        dataService.generateReport();
        JOptionPane.showMessageDialog(this, "Отчет создан успешно!",
                                    "Успех", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void refreshAllData() {
        refreshUsers();
        refreshWorkouts();
        refreshMemberships();
        updateSystemInfo();
    }
    
    private void refreshUsers() {
        usersModel.setRowCount(0);
        List<User> users = gymService.getAllUsers();
        
        for (User user : users) {
            usersModel.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUserRole(),
                user.isActive() ? "Да" : "Нет"
            });
        }
    }
    
    private void refreshWorkouts() {
        workoutsModel.setRowCount(0);
        List<Workout> workouts = gymService.getAllWorkouts();
        
        for (Workout workout : workouts) {
            workoutsModel.addRow(new Object[]{
                workout.getId(),
                workout.getName(),
                workout.getTrainer().getFullName(),
                workout.getStartTime().toString(),
                workout.getParticipants().size() + "/" + workout.getMaxParticipants(),
                String.format("%.2f", workout.getPrice()),
                workout.getType().getDisplayName()
            });
        }
    }
    
    private void refreshMemberships() {
        membershipsModel.setRowCount(0);
        List<Membership> memberships = gymService.getAllMemberships();
        
        for (Membership membership : memberships) {
            membershipsModel.addRow(new Object[]{
                membership.getId(),
                membership.getClient().getFullName(),
                membership.getType().name(),
                membership.getStartDate().toString(),
                membership.getEndDate().toString(),
                membership.getRemainingWorkouts(),
                membership.isValid() ? "Активен" : "Истек"
            });
        }
    }
    
    public void refreshData() {
        refreshAllData();
        tabbedPane.setSelectedIndex(0); // Переключение на первую вкладку
    }
}