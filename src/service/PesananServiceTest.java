package service;

import java.time.LocalDate;
import model.JadwalPO;
import model.Makanan;
import model.Pelanggan;
import model.Penjual;
import model.Pesanan;
import model.StatusPesanan;
import model.Toko;
import payment.PembayaranEWallet;
import payment.PembayaranTunai;
import repository.PesananMemoryRepository;
import repository.TokoMemoryRepository;

public class PesananServiceTest {
    public static void main(String[] args) throws Exception {
        boolean saldoNegatifDitolak = false;
        try {
            new PembayaranEWallet(-1);
        } catch (IllegalArgumentException e) {
            saldoNegatifDitolak = true;
        }
        assert saldoNegatifDitolak;

        Penjual penjual = new Penjual("S01", "Sari", "sari", "1234");
        Toko toko = new Toko("T01", "Warung Sari", "Jl. Mawar 1", "", penjual);
        penjual.setToko(toko);
        toko.tambahMenu(new Makanan("M01", "Ayam Geprek", 15000, "Normal"));
        JadwalPO jadwal = new JadwalPO("J01", LocalDate.now().minusDays(1), LocalDate.now(), LocalDate.now().plusDays(1), 5);
        toko.tambahJadwal(jadwal);

        Pelanggan pelanggan = new Pelanggan("P01", "Budi", "budi", "1234", "Jl. Melati 1", "08123");
        PesananMemoryRepository pesananRepo = new PesananMemoryRepository();
        TokoMemoryRepository tokoRepo = new TokoMemoryRepository();
        tokoRepo.simpan(toko);
        PesananService service = new PesananService(pesananRepo, tokoRepo);

        pelanggan.getKeranjang().tambahItem(toko.cariMenu("M01"), 2);
        Pesanan pesanan = service.checkout(pelanggan, toko, jadwal, new PembayaranTunai());

        assert "PSN-001".equals(pesanan.getIdPesanan());
        assert pesanan.hitungTotal() == 30000;
        assert jadwal.getKuotaTerpakai() == 2;
        assert pelanggan.getKeranjang().isKosong();
        assert pesananRepo.cariById(pesanan.getIdPesanan()).orElseThrow() == pesanan;

        pelanggan.getKeranjang().tambahItem(toko.cariMenu("M01"), 1);
        Pesanan pesananEWallet = service.checkout(pelanggan, toko, jadwal, new PembayaranEWallet(20_000));
        assert pesananEWallet.getStatus() == StatusPesanan.DIBAYAR;

        service.ubahStatus(pesanan.getIdPesanan(), StatusPesanan.DIPROSES);
        assert pesanan.getStatus() == StatusPesanan.DIPROSES;
        assert service.riwayat(pelanggan).size() == 2;
        assert service.pesananMasuk(toko).size() == 2;
    }
}
