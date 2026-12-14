package payment;

import exception.SaldoTidakCukupException;

public interface Pembayaran {
    String getNama();
    public void bayar(double jumlah) throws SaldoTidakCukupException;
}
