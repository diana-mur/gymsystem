package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final MainFrame mainFrame;
    private final GymService gymService;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;
    
    public LoginPanel(MainFrame mainFrame, GymService gymService) {
        this.mainFrame = mainFrame;
        this.gymService = gymService;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Панель для центрирования
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Заголовок
        JLabel titleLabel = new JLabel("Фитнес-центр 'Сила'");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Система записи на тренировки");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        centerPanel.add(subtitleLabel, gbc);
        
        // Разделитель
        JSeparator separator = new JSeparator();
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 20, 0);
        centerPanel.add(separator, gbc);
        
        // Поле имени пользователя
        gbc.gridwidth = 1;
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 0, 5, 10);
        centerPanel.add(new JLabel("Имя пользователя:"), gbc);
        
        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        centerPanel.add(usernameField, gbc);
        
        // Поле пароля
        gbc.gridy = 4;
        gbc.gridx = 0;
        centerPanel.add(new JLabel("Пароль:"), gbc);
        
        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        centerPanel.add(passwordField, gbc);
        
        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        loginButton = new JButton("Войти");
        loginButton.setPreferredSize(new Dimension(100, 35));
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> performLogin());
        
        registerButton = new JButton("Регистрация");
        registerButton.setPreferredSize(new Dimension(120, 35));
        registerButton.addActionListener(e -> showRegistrationDialog());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 10, 0);
        centerPanel.add(buttonPanel, gbc);
        
        // Статус
        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 6;
        centerPanel.add(statusLabel, gbc);
        
        // Тестовые данные
        JPanel testDataPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel testDataLabel = new JLabel("Тестовые данные:");
        JButton clientTestButton = new JButton("Клиент");
        clientTestButton.addActionListener(e -> {
            usernameField.setText("client1");
            passwordField.setText("client123");
        });
        
        JButton trainerTestButton = new JButton("Тренер");
        trainerTestButton.addActionListener(e -> {
            usernameField.setText("trainer1");
            passwordField.setText("trainer123");
        });
        
        JButton adminTestButton = new JButton("Админ");
        adminTestButton.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
        });
        
        testDataPanel.add(testDataLabel);
        testDataPanel.add(clientTestButton);
        testDataPanel.add(trainerTestButton);
        testDataPanel.add(adminTestButton);
        
        gbc.gridy = 7;
        gbc.insets = new Insets(30, 0, 0, 0);
        centerPanel.add(testDataPanel, gbc);
        
        // Добавление на панель
        setLayout(new BorderLayout());
        add(centerPanel, BorderLayout.CENTER);
        
        // Обработка нажатия Enter
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke("ENTER"), "login");
        getActionMap().put("login", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                performLogin();
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Заполните все поля!");
            return;
        }
        
        if (gymService.login(username, password)) {
            String role = gymService.getCurrentUser().getUserRole();
            
            switch (role) {
                case "CLIENT":
                    mainFrame.showPanel("CLIENT");
                    break;
                case "TRAINER":
                    mainFrame.showPanel("TRAINER");
                    break;
                case "ADMIN":
                    mainFrame.showPanel("ADMIN");
                    break;
            }
            
            showSuccess("Успешный вход! Добро пожаловать, " + 
                       gymService.getCurrentUser().getFirstName() + "!");
        } else {
            showError("Неверные данные для входа!");
        }
    }
    
    private void showRegistrationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Регистрация нового клиента", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        JTextField emailField = new JTextField(20);
        JTextField firstNameField = new JTextField(20);
        JTextField lastNameField = new JTextField(20);
        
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
        formPanel.add(new JLabel("Подтверждение пароля*:"), gbc);
        gbc.gridx = 1;
        formPanel.add(confirmPasswordField, gbc);
        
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
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton registerBtn = new JButton("Зарегистрироваться");
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String email = emailField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            
            // Валидация
            if (username.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Заполните обязательные поля!", 
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "Пароли не совпадают!", 
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(dialog, "Пароль должен быть не менее 6 символов!", 
                                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Регистрация
            gymService.registerClient(username, password, email, firstName, lastName);
            JOptionPane.showMessageDialog(dialog, "Регистрация успешна! Теперь вы можете войти в систему.", 
                                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        
        JButton cancelBtn = new JButton("Отмена");
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(registerBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
    }
    
    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(new Color(0, 150, 0));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
    }
}