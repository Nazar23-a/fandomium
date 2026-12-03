package com.example.demo;

import java.util.ArrayList;
import java.util.List;

public class AppUser {
    private String username;    // Логін або email (для входу)
    private String displayName; // Ім'я або нік (для відображення на сайті)
    private String password;
    private String email;
    private String registrationIp;
    private String role;
    private List<String> favorites = new ArrayList<>();

    public AppUser() {}

    public AppUser(String username, String displayName, String password, String role) {
        this.username = username;
        this.displayName = displayName;
        this.password = password;
        this.role = role;
        this.favorites = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRegistrationIp() {
        return registrationIp;
    }

    public void setRegistrationIp(String registrationIp) {
        this.registrationIp = registrationIp;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<String> getFavorites() {
        if (this.favorites == null) {
            this.favorites = new ArrayList<>();
        }
        return this.favorites;
    }

    public void setFavorites(List<String> favorites) {
        this.favorites = favorites;
    }
}
