package com.gymsystem.domain.repository;

import com.gymsystem.domain.model.Membership;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MembershipRepository extends FileRepository<Membership, Long> {
    
    public MembershipRepository() {
        super("memberships.dat");
    }
    
    @Override
    protected void updateNextId() {
        nextId = items.stream()
                .mapToLong(Membership::getId)
                .max()
                .orElse(0L) + 1;
    }
    
    @Override
    protected Long getItemId(Membership item) {
        return item.getId();
    }
    
    @Override
    protected void setId(Membership item, Long id) {
        try {
            java.lang.reflect.Field field = Membership.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(item, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set membership ID", e);
        }
    }
    
    @Override
    protected void incrementId() {
        if (nextId == null) {
            nextId = 1L;
        } else {
            nextId++;
        }
    }
    
    public Optional<Membership> findByClientId(Long clientId) {
        return items.stream()
                .filter(m -> m.getClient().getId().equals(clientId))
                .findFirst();
    }
    
    public List<Membership> findExpiringMemberships(int daysBeforeExpiration) {
        LocalDate threshold = LocalDate.now().plusDays(daysBeforeExpiration);
        return items.stream()
                .filter(m -> m.getEndDate().isBefore(threshold) 
                          && m.getEndDate().isAfter(LocalDate.now()))
                .toList();
    }
    
    public List<Membership> findActiveMemberships() {
        return items.stream()
                .filter(Membership::isValid)
                .toList();
    }
    
    public List<Membership> findByType(Membership.MembershipType type) {
        return items.stream()
                .filter(m -> m.getType() == type)
                .toList();
    }
}