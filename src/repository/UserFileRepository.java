package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Pelanggan;
import model.Penjual;
import model.User;

/**
 * Penyimpanan akun user secara persisten ke file lokal UTF-8.
 * Password hanya disimpan dalam bentuk salted PBKDF2 hash (tidak pernah plaintext).
 */
public class UserFileRepository implements UserRepository {

    private static final String HEADER = "# TheOrder Persistent User Store v1 (PBKDF2-HMAC-SHA256)";
    private final Path storagePath;
    private final Map<String, User> data = new LinkedHashMap<>();

    public UserFileRepository() {
        this(Path.of("data", "users.dat"));
    }

    public UserFileRepository(Path storagePath) {
        if (storagePath == null) {
            throw new IllegalArgumentException("Path penyimpanan user tidak boleh kosong");
        }
        this.storagePath = storagePath;
        muatDariFile();
    }

    public Path getStoragePath() {
        return storagePath;
    }

    @Override
    public synchronized void simpan(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh kosong");
        }
        String key = normalizeKey(user.getUsername());
        if (data.containsKey(key)) {
            throw new IllegalArgumentException("Username sudah terdaftar");
        }
        data.put(key, user);
        simpanKeFile();
    }

    @Override
    public synchronized Optional<User> cariByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(normalizeKey(username)));
    }

    @Override
    public synchronized boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return data.containsKey(normalizeKey(username));
    }

    @Override
    public synchronized List<User> semua() {
        return new ArrayList<>(data.values());
    }

    private void muatDariFile() {
        if (!Files.exists(storagePath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                User parsed = parseLine(line);
                if (parsed != null) {
                    data.put(normalizeKey(parsed.getUsername()), parsed);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal membaca data akun dari " + storagePath, ex);
        }
    }

    private void simpanKeFile() {
        try {
            Path parent = storagePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            for (User user : data.values()) {
                lines.add(formatLine(user));
            }

            Path tempFile = storagePath.toAbsolutePath().resolveSibling(storagePath.getFileName() + ".tmp");
            Files.write(tempFile, lines, StandardCharsets.UTF_8);
            Files.move(tempFile, storagePath.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal menyimpan data akun ke " + storagePath, ex);
        }
    }

    private String formatLine(User user) {
        String key = normalizeKey(user.getUsername());
        if (user instanceof Pelanggan p) {
            return String.join("|",
                "PELANGGAN",
                key,
                encode(p.getId()),
                encode(p.getNama()),
                encode(p.getUsername()),
                p.getPasswordHash(),
                encode(p.getAlamat()),
                encode(p.getNoHp())
            );
        }
        if (user instanceof Penjual s) {
            return String.join("|",
                "PENJUAL",
                key,
                encode(s.getId()),
                encode(s.getNama()),
                encode(s.getUsername()),
                s.getPasswordHash(),
                "",
                ""
            );
        }
        throw new IllegalArgumentException("Tipe user tidak didukung untuk penyimpanan: " + user.getClass().getName());
    }

    private User parseLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 8) {
            return null;
        }
        String role = parts[0];
        String id = decode(parts[2]);
        String nama = decode(parts[3]);
        String username = decode(parts[4]);
        String passwordHash = parts[5];

        if ("PELANGGAN".equals(role)) {
            String alamat = decode(parts[6]);
            String noHp = decode(parts[7]);
            return new Pelanggan(id, nama, username, passwordHash, alamat, noHp);
        }
        if ("PENJUAL".equals(role)) {
            return new Penjual(id, nama, username, passwordHash);
        }
        return null;
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return "";
        }
        return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
    }

    private String normalizeKey(String username) {
        return username.trim().toLowerCase();
    }
}
