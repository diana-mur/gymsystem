package com.gymsystem.domain.model;

import java.io.Serializable;

public class Gym implements Serializable {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private int capacity;
    private String facilities;

    public Gym(Long id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public Gym(Long id, String name, String address, String phone, 
               String email, int capacity, String facilities) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.capacity = capacity;
        this.facilities = facilities;
    }

    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public String getAddress() { 
        return address; 
    }
    
    public void setAddress(String address) { 
        this.address = address; 
    }
    
    public String getPhone() { 
        return phone; 
    }
    
    public void setPhone(String phone) { 
        this.phone = phone; 
    }
    
    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }
    
    public int getCapacity() { 
        return capacity; 
    }
    
    public void setCapacity(int capacity) { 
        this.capacity = capacity; 
    }
    
    public String getFacilities() { 
        return facilities; 
    }
    
    public void setFacilities(String facilities) { 
        this.facilities = facilities; 
    }

    @Override
    public String toString() {
        return name + " (" + address + ")";
    }
}
