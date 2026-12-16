package repository;

import java.util.List;
import java.util.Optional;
import model.User;

public interface UserRepository {
    void simpan(User user);
    Optional<User> cariByUsername(String username);
    boolean existsByUsername(String username);
    List<User> semua();
}
