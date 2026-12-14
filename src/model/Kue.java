package model;

public class Kue extends Menu {

    private String ukuran;
    private double biayaTopping;

    public Kue(String idMenu, String nama, double harga, int stok, String ukuran, double biayaTopping) {
        super(idMenu, nama, harga, stok);
        setUkuran(ukuran);
        setBiayaTopping(biayaTopping);
    }

    public void setUkuran(String ukuran) {
        if (ukuran == null || ukuran.trim().isEmpty()) {
            throw new IllegalArgumentException("Ukuran kue tidak boleh kosong!");
        }
        this.ukuran = ukuran;
    }

    public void setBiayaTopping(double biayaTopping) {
        if (biayaTopping < 0) {
            throw new IllegalArgumentException("Biaya topping tidak boleh negatif!");
        }
        this.biayaTopping = biayaTopping;
    }

    public String getUkuran() {
        return ukuran;
    }

    public double getBiayaTopping() {
        return biayaTopping;
    }

    @Override
    public double hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0!");
        }
        return (getHarga() + biayaTopping) * jumlah;
    }

    @Override
    public String getKategori() {
        return "Kue";
    }
}
