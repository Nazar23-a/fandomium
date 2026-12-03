package com.example.demo;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class JsonUserService implements UserDetailsService {

    private final File file = new File("users.json");
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final PasswordEncoder passwordEncoder;

    public JsonUserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public synchronized List<AppUser> loadUsers() {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(file, new TypeReference<List<AppUser>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public synchronized void registerUser(String displayName, String email, String rawPassword, String clientIp) {
        String cleanDisplayName = displayName != null ? displayName.trim() : "";
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";

        if (cleanDisplayName.isEmpty() || cleanEmail.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Усі поля мають бути заповнені!");
        }

        if (cleanDisplayName.toLowerCase().contains("admin")) {
            throw new IllegalArgumentException("Нікнейм не може містити слово admin!");
        }

        if (cleanDisplayName.length() > 25) {
            throw new IllegalArgumentException("Нікнейм занадто довгий (максимум 25 символів)!");
        }

        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            throw new IllegalArgumentException("Введи коректну адресу email!");
        }

        List<AppUser> users = loadUsers();

        boolean emailExists = users.stream().anyMatch(u -> 
                (u.getEmail() != null && u.getEmail().equalsIgnoreCase(cleanEmail)) ||
                u.getUsername().equalsIgnoreCase(cleanEmail)
        );
        if (emailExists) {
            throw new IllegalArgumentException("Цей email вже зареєстрований!");
        }

        if (clientIp != null && !clientIp.isEmpty()) {
            long ipCount = users.stream()
                    .filter(u -> clientIp.equals(u.getRegistrationIp()))
                    .count();
            if (ipCount >= 1) {
                throw new IllegalArgumentException("З вашої IP-адреси вже створено акаунт!");
            }
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);
        AppUser newUser = new AppUser(cleanEmail, cleanDisplayName, encodedPassword, "USER");
        newUser.setEmail(cleanEmail);
        newUser.setRegistrationIp(clientIp);

        users.add(newUser);

        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, users);
        } catch (Exception e) {
            throw new RuntimeException("Помилка збереження користувача у файл", e);
        }
    }

    public synchronized void registerOAuthUser(String email, String name) {
        List<AppUser> users = loadUsers();
        boolean exists = users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(email));
        if (!exists) {
            users.add(new AppUser(email, name, "GOOGLE_ACCOUNT", "USER"));
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(file, users);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public String getDisplayName(String username) {
        return loadUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .map(AppUser::getDisplayName)
                .findFirst()
                .orElse(username);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return loadUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .map(u -> User.builder()
                        .username(u.getUsername())
                        .password(u.getPassword())
                        .roles(u.getRole())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Користувача не знайдено"));
    }

    public List<String> getUserFavorites(String username) {
        return loadUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .map(AppUser::getFavorites)
                .findFirst()
                .orElse(new ArrayList<>());
    }

    public synchronized List<String> toggleFavorite(String username, String fandomId) {
        List<AppUser> users = loadUsers();
        AppUser user = users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Користувача не знайдено"));

        List<String> favs = user.getFavorites();
        if (favs.contains(fandomId)) {
            favs.remove(fandomId);
        } else {
            favs.add(fandomId);
        }

        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, users);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return favs;
    }
}
