package service;

import java.util.List;
import model.User;
import repository.UserMemoryRepository;
import repository.UserRepository;

public class AuthService {
    private final UserRepository userRepo;
    private User currentUser;

    public AuthService() {
        this(new UserMemoryRepository());
    }

    public AuthService(UserRepository userRepo) {
        if (userRepo == null) {
            throw new IllegalArgumentException("User repository tidak boleh kosong");
        }
        this.userRepo = userRepo;
    }

    public void daftarkan(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh kosong");
        }
        if (userRepo.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username sudah terdaftar");
        }
        userRepo.simpan(user);
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi");
        }
        User user = userRepo.cariByUsername(username).orElse(null);
        // pesan sengaja sama untuk dua kasus, supaya tidak membocorkan username mana yang terdaftar
        if (user == null || !user.cekPassword(password)) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> semuaUser() {
        return userRepo.semua();
    }
}
