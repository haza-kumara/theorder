package model;

public class Minuman extends Menu {

    private int volumeMl;

    public Minuman(String idMenu, String nama, double harga, int stok, int volumeMl) {
        super(idMenu, nama, harga, stok);
        setVolumeMl(volumeMl);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume minuman harus lebih dari 0 ml!");
        }
        this.volumeMl = volumeMl;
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
