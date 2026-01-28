package com.gymsystem.domain.repository;

import com.gymsystem.util.FileStorage;
import java.io.Serializable;
import java.util.*;
import java.util.function.Predicate;

public abstract class FileRepository<T extends Serializable, ID> {
    protected List<T> items;
    protected final String filename;
    protected ID nextId;
    
    public FileRepository(String filename) {
        this.filename = filename;
        this.items = new ArrayList<>();
        loadFromFile();
    }
    
    @SuppressWarnings("unchecked")
    protected void loadFromFile() {
        Object data = FileStorage.loadFromFile(filename);
        if (data instanceof List) {
            items = (List<T>) data;
            updateNextId();
        }
    }
    
    protected void saveToFile() {
        FileStorage.saveToFile(filename, items);
    }
    
    protected abstract void updateNextId();
    protected abstract ID getItemId(T item);
    protected abstract void setId(T item, ID id);
    
    public Optional<T> findById(ID id) {
        return items.stream()
                .filter(item -> getItemId(item).equals(id))
                .findFirst();
    }
    
    public List<T> findAll() {
        return new ArrayList<>(items);
    }
    
    public List<T> findByPredicate(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .toList();
    }
    
    public T save(T item) {
        ID itemId = getItemId(item);
        
        if (itemId == null) {
            setId(item, nextId);
            incrementId();
            items.add(item);
        } else {
            // Обновление существующего элемента
            items.removeIf(i -> getItemId(i).equals(itemId));
            items.add(item);
        }
        
        saveToFile();
        return item;
    }
    
    public boolean delete(ID id) {
        boolean removed = items.removeIf(item -> getItemId(item).equals(id));
        if (removed) {
            saveToFile();
        }
        return removed;
    }
    
    public int count() {
        return items.size();
    }
    
    protected abstract void incrementId();
}