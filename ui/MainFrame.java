package com.gymsystem.ui;

import com.gymsystem.domain.service.GymService;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final GymService gymService;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private LoginPanel loginPanel;
    private ClientPanel clientPanel;
    private TrainerPanel trainerPanel;
    private AdminPanel adminPanel;
    
    public MainFrame() {
        this.gymService = new GymService();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Система записи в спортзал - Фитнес-центр 'Сила'");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Иконка приложения
        try {
            ImageIcon icon = new ImageIcon("icon.png");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Иконка не обязательна
        }
        
        // Создание главной панели с CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Создание панелей
        loginPanel = new LoginPanel(this, gymService);
        clientPanel = new ClientPanel(this, gymService);
        trainerPanel = new TrainerPanel(this, gymService);
        adminPanel = new AdminPanel(this, gymService);
        
        // Добавление панелей
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(clientPanel, "CLIENT");
        mainPanel.add(trainerPanel, "TRAINER");
        mainPanel.add(adminPanel, "ADMIN");
        
        add(mainPanel);
        
        // Показываем панель логина
        showPanel("LOGIN");
        
        // Центрирование окна
        setLocationRelativeTo(null);
    }
    
    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        
        switch (panelName) {
            case "CLIENT":
                clientPanel.refreshData();
                setTitle("Фитнес-центр 'Сила' - Клиент");
                break;
            case "TRAINER":
                trainerPanel.refreshData();
                setTitle("Фитнес-центр 'Сила' - Тренер");
                break;
            case "ADMIN":
                adminPanel.refreshData();
                setTitle("Фитнес-центр 'Сила' - Администратор");
                break;
            default:
                setTitle("Фитнес-центр 'Сила' - Вход в систему");
        }
    }
    
    public GymService getGymService() {
        return gymService;
    }
        public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}