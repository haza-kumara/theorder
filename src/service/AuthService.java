package service;

import java.util.HashMap;
import java.util.Map;
import model.User;

public class AuthService {
    private final Map<String, User> daftarUser = new HashMap<>();

    public void daftarkan(User user) {
        String key = user.getUsername().toLowerCase();
        if (daftarUser.containsKey(key)) {
            throw new IllegalArgumentException("Username sudah terdaftar");
        }
        daftarUser.put(key, user);
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi");
        }
        User user = daftarUser.get(username.trim().toLowerCase());
        // pesan sengaja sama untuk dua kasus, supaya tidak membocorkan username mana yang terdaftar
        if (user == null || !user.cekPassword(password)) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        return user;
    }
}