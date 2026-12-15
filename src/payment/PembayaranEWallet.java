package payment;

import exception.SaldoTidakCukupException;

public class PembayaranEWallet implements Pembayaran {
    private double saldo;

    public PembayaranEWallet(double saldoAwal) {
        if (saldoAwal < 0) {
            throw new IllegalArgumentException("Saldo tidak boleh negatif!");
        }
        this.saldo = saldoAwal;
    }

    public double getSaldo() {
        return saldo;
    }

    @Override
    public String getNama() {
        return "E-Wallet";
    }

    @Override
    public void bayar(double jumlah) throws SaldoTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0!");
        }
        if (jumlah > saldo) {
            throw new SaldoTidakCukupException("Saldo tidak cukup untuk melakukan pembayaran! Saldo saat ini: Rp" + saldo);
        }
        saldo -= jumlah;

    }

}
