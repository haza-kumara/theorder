package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.User;

public class UserMemoryRepository implements UserRepository {
    private final Map<String, User> data = new LinkedHashMap<>();

    @Override
    public void simpan(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh kosong");
        }
        String key = normalizeKey(user.getUsername());
        if (data.containsKey(key)) {
            throw new IllegalArgumentException("Username sudah terdaftar");
        }
        data.put(key, user);
    }

    @Override
    public Optional<User> cariByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(normalizeKey(username)));
    }

    @Override
    public boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return data.containsKey(normalizeKey(username));
    }

    @Override
    public List<User> semua() {
        return new ArrayList<>(data.values());
    }

    private String normalizeKey(String username) {
        return username.trim().toLowerCase();
    }
}
