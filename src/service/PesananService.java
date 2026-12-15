package service;

import exception.KuotaPenuhException;
import exception.SaldoTidakCukupException;
import java.time.LocalDate;
import java.util.List;
import model.ItemPesanan;
import model.JadwalPO;
import model.Keranjang;
import model.Menu;
import model.Pelanggan;
import model.Pesanan;
import model.StatusPesanan;
import model.Toko;
import payment.Pembayaran;
import payment.PembayaranEWallet;
import payment.PembayaranTransfer;
import payment.PembayaranTunai;
import repository.PesananRepository;
import repository.TokoRepository;

public class PesananService {
    private final PesananRepository pesananRepo;
    private final TokoRepository tokoRepo;
    private final List<Pembayaran> metodePembayaran = List.of(
        new PembayaranTunai(),
        new PembayaranEWallet(500_000),
        new PembayaranTransfer("BCA")
    );
    private int counter = 1;

    public PesananService(PesananRepository pesananRepo, TokoRepository tokoRepo) {
        if (pesananRepo == null || tokoRepo == null) {
            throw new IllegalArgumentException("Repository tidak boleh kosong");
        }
        this.pesananRepo = pesananRepo;
        this.tokoRepo = tokoRepo;
    }

    public List<Toko> daftarToko() {
        return tokoRepo.semua();
    }

    public List<Pembayaran> getMetodePembayaran() {
        return metodePembayaran;
    }

    public void tambahKeKeranjang(Pelanggan pelanggan, Toko toko, String idMenu, int jumlah) {
        if (pelanggan == null || toko == null) {
            throw new IllegalArgumentException("Pelanggan dan toko tidak boleh kosong");
        }
        Menu menu = toko.cariMenu(idMenu);
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak ditemukan");
        }
        pelanggan.getKeranjang().tambahItem(menu, jumlah);
    }

    public Pesanan checkout(Pelanggan pelanggan, Toko toko, JadwalPO jadwal, Pembayaran pembayaran)
            throws KuotaPenuhException, SaldoTidakCukupException {
        if (pelanggan == null || toko == null || jadwal == null || pembayaran == null) {
            throw new IllegalArgumentException("Data pesanan tidak boleh kosong");
        }
        if (!toko.getDaftarJadwal().contains(jadwal)) {
            throw new IllegalArgumentException("Jadwal tidak terdaftar pada toko");
        }
        if (!jadwal.isBuka(LocalDate.now())) {
            throw new IllegalStateException("Jadwal PO tidak sedang dibuka");
        }

        Keranjang keranjang = pelanggan.getKeranjang();
        List<ItemPesanan> daftarItem = keranjang.getDaftarItem();
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong");
        }

        int jumlahItem = daftarItem.stream().mapToInt(ItemPesanan::getJumlah).sum();
        if (jumlahItem > jadwal.sisaKuota()) {
            throw new KuotaPenuhException("Kuota jadwal PO tidak cukup! Sisa: " + jadwal.sisaKuota());
        }

        Pesanan pesanan = new Pesanan("PSN-" + String.format("%03d", counter++), pelanggan, toko, jadwal, daftarItem);
        pembayaran.bayar(keranjang.hitungTotal());
        if (!(pembayaran instanceof PembayaranTunai)) {
            pesanan.ubahStatus(StatusPesanan.DIBAYAR);
        }
        jadwal.pakaiKuota(jumlahItem);
        pesananRepo.simpan(pesanan);
        keranjang.kosongkan();
        return pesanan;
    }

    public void ubahStatus(String idPesanan, StatusPesanan statusBaru) {
        Pesanan pesanan = pesananRepo.cariById(idPesanan)
            .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan"));
        pesanan.ubahStatus(statusBaru);
    }

    public List<Pesanan> riwayat(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh kosong");
        }
        return pesananRepo.cariByPelanggan(pelanggan.getId());
    }

    public List<Pesanan> pesananMasuk(Toko toko) {
        if (toko == null) {
            throw new IllegalArgumentException("Toko tidak boleh kosong");
        }
        return pesananRepo.cariByToko(toko.getNamaToko());
    }
}
