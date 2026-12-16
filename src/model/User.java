package model;

public abstract class User {

    private String id;
    private String nama;
    private String username;
    private String password;

    public User(String id, String nama, String username, String password) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID user tidak boleh kosong!");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama user tidak boleh kosong!");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong!");
        }
        this.id = id.trim();
        this.nama = nama.trim();
        this.username = username.trim();
        this.password = PasswordHasher.isHashed(password) ? password : PasswordHasher.hash(password);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return password;
    }

    public boolean cekPassword(String inputPassword) {
        if (inputPassword == null) {
            return false;
        }
        return PasswordHasher.verify(inputPassword, this.password);
    }

    public abstract String getRole();
}
