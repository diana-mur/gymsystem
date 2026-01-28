package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import com.gymsystem.domain.model.*;
import com.gymsystem.util.DateUtil;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ClientPanel extends JPanel {
    private final MainFrame mainFrame;
    private final GymService gymService;
    
    private JTable workoutsTable;
    private JTable bookingsTable;
    private DefaultTableModel workoutsModel;
    private DefaultTableModel bookingsModel;
    private JLabel welcomeLabel;
    private JLabel membershipLabel;
    
    public ClientPanel(MainFrame mainFrame, GymService gymService) {
        this.mainFrame = mainFrame;
        this.gymService = gymService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Верхняя панель с информацией
        JPanel topPanel = createTopPanel();
        
        // Основная панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Вкладка с доступными тренировками
        JPanel workoutsPanel = createWorkoutsPanel();
        tabbedPane.addTab("Доступные тренировки", workoutsPanel);
        
        // Вкладка с моими бронированиями
        JPanel bookingsPanel = createBookingsPanel();
        tabbedPane.addTab("Мои записи", bookingsPanel);
        
        // Вкладка с информацией об абонементе
        JPanel membershipPanel = createMembershipPanel();
        tabbedPane.addTab("Мой абонемент", membershipPanel);
        
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Приветствие
        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Кнопки управления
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
    
    private JPanel createWorkoutsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Модель таблицы
        workoutsModel = new DefaultTableModel(
            new Object[]{"ID", "Название", "Тренер", "Дата и время", "Длительность", 
                        "Свободно мест", "Цена", "Тип", "Записаться"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Только кнопка "Записаться" редактируема
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 8) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };
        
        workoutsTable = new JTable(workoutsModel);
        workoutsTable.setRowHeight(30);
        workoutsTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        workoutsTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        // Настройка столбцов
        TableColumnModel columnModel = workoutsTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);
        columnModel.getColumn(1).setPreferredWidth(150);
        columnModel.getColumn(2).setPreferredWidth(100);
        columnModel.getColumn(3).setPreferredWidth(150);
        columnModel.getColumn(4).setPreferredWidth(80);
        columnModel.getColumn(5).setPreferredWidth(80);
        columnModel.getColumn(6).setPreferredWidth(70);
        columnModel.getColumn(7).setPreferredWidth(100);
        columnModel.getColumn(8).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(workoutsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Панель фильтров
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> typeFilter = new JComboBox<>(new String[]{"Все", "Йога", "Кардио", 
                                                                   "Силовая", "Кроссфит", "Пилатес", "Танцы"});
        JButton filterButton = new JButton("Фильтровать");
        filterButton.addActionListener(e -> applyWorkoutFilter((String) typeFilter.getSelectedItem()));
        
        filterPanel.add(new JLabel("Тип тренировки:"));
        filterPanel.add(typeFilter);
        filterPanel.add(filterButton);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel createBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        bookingsModel = new DefaultTableModel(
            new Object[]{"ID", "Название", "Тренер", "Дата и время", "Статус", "Отменить"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Только кнопка "Отменить" редактируема
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };
        
        bookingsTable = new JTable(bookingsModel);
        bookingsTable.setRowHeight(30);
        bookingsTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        bookingsTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMembershipPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        membershipLabel = new JLabel();
        membershipLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(membershipLabel, gbc);
        
        // Кнопка продления абонемента
        JButton extendButton = new JButton("Продлить абонемент");
        extendButton.addActionListener(e -> showExtendMembershipDialog());
        
        gbc.gridy = 1;
        panel.add(extendButton, gbc);
        
        // История тренировок
        JLabel historyLabel = new JLabel("История посещений:");
        historyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        gbc.gridy = 2;
        panel.add(historyLabel, gbc);
        
        JTextArea historyArea = new JTextArea(10, 40);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(historyArea), gbc);
        
        return panel;
    }
    
    private void applyWorkoutFilter(String type) {
        // Фильтрация тренировок по типу
        refreshData();
    }
    
    private void showExtendMembershipDialog() {
        Client client = (Client) gymService.getCurrentUser();
        Membership membership = client.getMembership();
        
        if (membership == null) {
            JOptionPane.showMessageDialog(this, "У вас нет активного абонемента!", 
                                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Продление абонемента", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        infoPanel.add(new JLabel("Текущий абонемент: " + membership.getType().name()));
        infoPanel.add(new JLabel("Действителен до: " + DateUtil.formatDate(membership.getEndDate())));
        infoPanel.add(new JLabel("Осталось занятий: " + membership.getRemainingWorkouts()));
        
        JPanel extensionPanel = new JPanel(new FlowLayout());
        extensionPanel.add(new JLabel("Продлить на:"));
        JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));
        extensionPanel.add(daysSpinner);
        extensionPanel.add(new JLabel("дней"));
        
        infoPanel.add(extensionPanel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton extendBtn = new JButton("Продлить");
        extendBtn.addActionListener(e -> {
            int days = (Integer) daysSpinner.getValue();
            membership.extend(days);
            JOptionPane.showMessageDialog(dialog, "Абонемент успешно продлен на " + days + " дней!", 
                                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshData();
        });
        
        JButton cancelBtn = new JButton("Отмена");
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(extendBtn);
        
        dialog.add(infoPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    public void refreshData() {
        // Обновление приветствия
        Client client = (Client) gymService.getCurrentUser();
        welcomeLabel.setText("Добро пожаловать, " + client.getFirstName() + " " + client.getLastName() + "!");
        
        // Обновление информации об абонементе
        updateMembershipInfo();
        
        // Обновление списка тренировок
        workoutsModel.setRowCount(0);
        List<Workout> workouts = gymService.getAvailableWorkouts();
        
        for (Workout workout : workouts) {
            long duration = DateUtil.minutesBetween(workout.getStartTime(), workout.getEndTime());
            workoutsModel.addRow(new Object[]{
                workout.getId(),
                workout.getName(),
                workout.getTrainer().getFullName(),
                DateUtil.formatDateTime(workout.getStartTime()),
                duration + " мин.",
                workout.getAvailableSlots() + "/" + workout.getMaxParticipants(),
                String.format("%.2f руб.", workout.getPrice()),
                workout.getType().getDisplayName(),
                "Записаться"
            });
        }
        
        // Обновление бронирований
        bookingsModel.setRowCount(0);
        List<Workout> bookings = gymService.getWorkoutsForCurrentUser();
        
        for (Workout workout : bookings) {
            String status = workout.getStartTime().isBefore(java.time.LocalDateTime.now()) 
                          ? "Завершена" : "Забронирована";
            
            bookingsModel.addRow(new Object[]{
                workout.getId(),
                workout.getName(),
                workout.getTrainer().getFullName(),
                DateUtil.formatDateTime(workout.getStartTime()),
                status,
                "Отменить"
            });
        }
    }
    
    private void updateMembershipInfo() {
        Client client = (Client) gymService.getCurrentUser();
        Membership membership = client.getMembership();
        
        if (membership != null) {
            StringBuilder info = new StringBuilder();
            info.append("<html><b>Информация об абонементе:</b><br>");
            info.append("Тип: ").append(membership.getType().name()).append("<br>");
            info.append("Начало: ").append(DateUtil.formatDate(membership.getStartDate())).append("<br>");
            info.append("Окончание: ").append(DateUtil.formatDate(membership.getEndDate())).append("<br>");
            info.append("Осталось дней: ").append(membership.getDaysUntilExpiration()).append("<br>");
            info.append("Осталось занятий: ").append(membership.getRemainingWorkouts()).append("<br>");
            info.append("Статус: ").append(membership.isValid() ? "Активен" : "Не активен").append("</html>");
            
            membershipLabel.setText(info.toString());
        } else {
            membershipLabel.setText("Абонемент не найден");
        }
    }
    
    // Классы для кнопок в таблице
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            
            // Настройка внешнего вида кнопки
            if ("Записаться".equals(value)) {
                setBackground(new Color(0, 153, 76));
                setForeground(Color.WHITE);
            } else if ("Отменить".equals(value)) {
                setBackground(new Color(204, 0, 0));
                setForeground(Color.WHITE);
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            
            setBorderPainted(false);
            setFocusPainted(false);
            
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private boolean isBooking; // true для записи, false для отмены
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isBooking = label.equals("Записаться");
            isPushed = true;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = isBooking ? workoutsTable.getEditingRow() : bookingsTable.getEditingRow();
                Long workoutId = isBooking ? 
                    (Long) workoutsModel.getValueAt(row, 0) : 
                    (Long) bookingsModel.getValueAt(row, 0);
                
                if (isBooking) {
                    boolean success = gymService.bookWorkout(workoutId);
                    if (success) {
                        JOptionPane.showMessageDialog(button, 
                            "Вы успешно записались на тренировку!",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(button, 
                            "Не удалось записаться на тренировку. Проверьте абонемент.",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    int confirm = JOptionPane.showConfirmDialog(button,
                        "Вы уверены, что хотите отменить бронирование?",
                        "Подтверждение", JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean success = gymService.cancelBooking(workoutId);
                        if (success) {
                            JOptionPane.showMessageDialog(button, 
                                "Бронирование отменено!",
                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(button, 
                                "Не удалось отменить бронирование!",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
            isPushed = false;
            return label;
        }
    }
}