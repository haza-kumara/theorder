package model;

public class Makanan extends Menu {

    private String porsi;

    public Makanan(String idMenu, String nama, double harga, int stok, String porsi) {
        super(idMenu, nama, harga, stok);
        setPorsi(porsi);
    }

    public String getPorsi() {
        return porsi;
    }

    public void setPorsi(String porsi) {
        if (porsi == null || porsi.trim().isEmpty()) {
            throw new IllegalArgumentException("Porsi makanan tidak boleh kosong!");
        }
        this.porsi = porsi;
    }

    @Override
    public double hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        double total = getHarga() * jumlah;
        if (jumlah >= 10) {
            total = total * 0.9;
        }
        return total;
    }

    @Override
    public String getKategori() {
        return "Makanan";
    }
}
