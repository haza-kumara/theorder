package payment;

public class PembayaranTunai implements Pembayaran {
    @Override
    public String getNama() {
        return "Tunai (bayar saat diambil)";
    }
    
    @Override
    public void bayar(double jumlah){
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0!");
        }
    }
}
