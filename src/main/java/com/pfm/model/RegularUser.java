package com.pfm.model;

public class RegularUser extends User {
    public RegularUser(String username, String passwordHash) {
        super(username, passwordHash, "USER");
    }
}
