package com.gymsystem; 
 
import com.gymsystem.ui.MainFrame; 
import javax.swing.*; 
 
public class MainApp { 
    public static void main(String[] args) { 
        System.out.println("Starting Fitness Center 'Sila'..."); 
 
        // Create directories 
        new java.io.File("data").mkdirs(); 
        new java.io.File("reports").mkdirs(); 
        new java.io.File("backups").mkdirs(); 
 
        // Use SwingUtilities.invokeLater with Runnable 
        SwingUtilities.invokeLater(new Runnable() { 
            public void run() { 
                try { 
                    MainFrame frame = new MainFrame(); 
                    frame.setVisible(true); 
                    System.out.println("Application started successfully!"); 
                } catch (Exception e) { 
                    e.printStackTrace(); 
                    JOptionPane.showMessageDialog(null, 
                        "Error: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE); 
                } 
            } 
        }); 
    } 
} 
