package payment;

public class PembayaranTransfer implements Pembayaran {
    private final String Bank;   

    public PembayaranTransfer(String Bank) {
        this.Bank = Bank;
    }

    @Override
    public String getNama() {
        return "Transfer Bank " + Bank;
    }

    @Override
    public void bayar(double jumlah) {
        if (jumlah <= 0) 
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0!");
    }
}
