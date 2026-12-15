package model;

public class Minuman extends Menu {

    private String size; // 1 untuk small, 2 untuk medium, 3 untuk large

    public Minuman(String idMenu, String nama, double harga, String size) {
        super(idMenu, nama, harga);
        setSize(size);
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("Ukuran minuman tidak boleh kosong!");
        }
        this.size = size;
    }

    @Override
    public double hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        return getHarga() * jumlah;
    }

    @Override
    public String getKategori() {
        return "Minuman";
    }
}
