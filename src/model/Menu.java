package model;

import exception.StokTidakCukupException;

public abstract class Menu {

    private String idMenu;
    private String nama;
    private double harga;
    private int stok;

    public Menu(String idMenu, String nama, double harga, int stok) {
        if (idMenu == null || idMenu.trim().isEmpty()) {
            throw new IllegalArgumentException("ID menu tidak boleh kosong");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong");
        }
        this.idMenu = idMenu;
        this.nama = nama;
        setHarga(harga);
        setStok(stok);
    }

    public String getIdMenu() {
        return idMenu;
    }

    public String getNama() {
        return nama;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public void setHarga(double harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga menu harus lebih dari 0!");
        }
        this.harga = harga;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok menu tidak boleh negatif!");
        }
        this.stok = stok;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0!");
        }
        if (jumlah > this.stok) {
            throw new StokTidakCukupException("Stok " + this.nama + " tidak cukup! Sisa: " + this.stok);
        }
        this.stok = this.stok - jumlah;
    }

    public abstract double hitungHarga(int jumlah);

    public abstract String getKategori();
}
