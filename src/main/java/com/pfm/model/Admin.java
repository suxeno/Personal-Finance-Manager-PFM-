package com.pfm.model;

public class Admin extends User {
    public Admin(String username, String passwordHash) {
        super(username, passwordHash, "ADMIN");
    }
}
