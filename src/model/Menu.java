package model;

public abstract class Menu {

    private String idMenu;
    private String nama;
    private double harga;

    public Menu(String idMenu, String nama, double harga) {
        if (idMenu == null || idMenu.trim().isEmpty()) {
            throw new IllegalArgumentException("ID menu tidak boleh kosong");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong");
        }
        this.idMenu = idMenu;
        this.nama = nama;
        setHarga(harga);
    }

    public String getIdMenu() {
        return idMenu;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga menu harus lebih dari 0!");
        }
        this.harga = harga;
    }

    public abstract double hitungHarga(int jumlah);

    public abstract String getKategori();
}
