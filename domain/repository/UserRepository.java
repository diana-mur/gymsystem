package com.gymsystem.domain.repository;

import com.gymsystem.domain.model.User;
import java.util.List;
import java.util.Optional;

public class UserRepository extends FileRepository<User, Long> {
    
    public UserRepository() {
        super("users.dat");
    }
    
    @Override
    protected void updateNextId() {
        nextId = items.stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0L) + 1;
    }
    
    @Override
    protected Long getItemId(User item) {
        return item.getId();
    }
    
    @Override
    protected void setId(User item, Long id) {
        item.setId(id);
    }
    
    @Override
    protected void incrementId() {
        if (nextId == null) {
            nextId = 1L;
        } else {
            nextId++;
        }
    }
    
    public Optional<User> findByUsername(String username) {
        return items.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }
    
    public Optional<User> authenticate(String username, String password) {
        return items.stream()
                .filter(user -> user.getUsername().equals(username) 
                             && user.getPassword().equals(password)
                             && user.isActive())
                .findFirst();
    }
    
    public List<User> findByRole(String role) {
        return items.stream()
                .filter(user -> user.getUserRole().equals(role))
                .toList();
    }
    
    public List<User> findActiveUsers() {
        return items.stream()
                .filter(User::isActive)
                .toList();
    }
    
    public boolean deactivateUser(Long userId) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setActive(false);
            save(user);
            return true;
        }
        return false;
    }
}