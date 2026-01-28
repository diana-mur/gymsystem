package com.gymsystem.util;

import java.io.*;
import java.nio.file.*;

public class FileStorage {
    
    public static void saveToFile(String filename, Object data) {
        try {
            Path path = Paths.get("data", filename);
            Files.createDirectories(path.getParent());
            
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(path.toFile()))) {
                oos.writeObject(data);
            }
            System.out.println("Данные сохранены в файл: " + path);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении файла: " + e.getMessage());
        }
    }
    
    public static Object loadFromFile(String filename) {
        try {
            Path path = Paths.get("data", filename);
            if (!Files.exists(path)) {
                return null;
            }
            
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(path.toFile()))) {
                return ois.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке файла: " + e.getMessage());
            return null;
        }
    }
    
    public static void saveTextToFile(String filename, String content) {
        try {
            Path path = Paths.get("reports", filename);
            Files.createDirectories(path.getParent());
            Files.writeString(path, content);
            System.out.println("Текстовый файл сохранен: " + path);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении текстового файла: " + e.getMessage());
        }
    }
}