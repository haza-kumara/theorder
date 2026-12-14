package model;

import java.util.ArrayList;
import java.util.List;

public class Pesanan {

    private String idPesanan;
    private Pelanggan pelanggan;
    private Toko toko;
    private JadwalPO jadwal;
    private List<ItemPesanan> daftarItem;
    private StatusPesanan status;

    public Pesanan(String idPesanan, Pelanggan pelanggan, Toko toko, JadwalPO jadwal, List<ItemPesanan> daftarItem) {
        if (idPesanan == null || idPesanan.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pesanan tidak boleh kosong!");
        }
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh kosong!");
        }
        if (toko == null) {
            throw new IllegalArgumentException("Toko tidak boleh kosong!");
        }
        if (jadwal == null) {
            throw new IllegalArgumentException("Jadwal PO tidak boleh kosong!");
        }
        if (daftarItem == null || daftarItem.isEmpty()) {
            throw new IllegalArgumentException("Daftar item pesanan tidak boleh kosong!");
        }
        this.idPesanan = idPesanan;
        this.pelanggan = pelanggan;
        this.toko = toko;
        this.jadwal = jadwal;
        this.daftarItem = new ArrayList<ItemPesanan>();
        for (ItemPesanan item : daftarItem) {
            this.daftarItem.add(new ItemPesanan(item.getMenu(), item.getJumlah()));
        }
        this.status = StatusPesanan.MENUNGGU_PEMBAYARAN;
    }

    public String getIdPesanan() {
        return idPesanan;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public Toko getToko() {
        return toko;
    }

    public JadwalPO getJadwal() {
        return jadwal;
    }

    public List<ItemPesanan> getDaftarItem() {
        return new ArrayList<ItemPesanan>(daftarItem);
    }

    public StatusPesanan getStatus() {
        return status;
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan item : daftarItem) {
            total = total + item.hitungSubtotal();
        }
        return total;
    }

    public void ubahStatus(StatusPesanan statusBaru) {
        if (statusBaru == null) {
            throw new IllegalArgumentException("Status pesanan tidak boleh kosong!");
        }
        this.status = statusBaru;
    }
}
