package com.gymsystem.domain.model;

import java.io.Serializable;

public class Admin extends User implements Serializable {

    public Admin(Long id, String username, String password, String email,
            String firstName, String lastName) {
        super(id, username, password, email, firstName, lastName);
    }

    @Override
    public String getUserRole() {
        return "ADMIN";
    }
}
