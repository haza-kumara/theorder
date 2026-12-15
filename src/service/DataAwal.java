package service;

import java.time.LocalDate;
import model.JadwalPO;
import model.Kue;
import model.Makanan;
import model.Minuman;
import model.Pelanggan;
import model.Penjual;
import model.Toko;
import repository.TokoRepository;

public class DataAwal {
    public static void isi(AuthService auth, TokoRepository tokoRepo) {
        Penjual sari = new Penjual("S01", "Sari", "sarisipenjual", "12345");
        Toko tokoSari = new Toko("T01", "Warung Makan Sari", "Pangkalan Jati No. 1", "Warung makan dengan menu ayam geprek dan minuman segar", sari);
        sari.setToko(tokoSari);
        tokoSari.tambahMenu(new Makanan("M01", "Ayam Geprek", 15000, "Normal"));
        tokoSari.tambahMenu(new Minuman("M02", "Es Teh Manis", 5000, "Normal"));
        tokoSari.tambahMenu(new Kue("M03", "Brownies", 12000, "Sedang", 3000));
        LocalDate hariIni = LocalDate.now();
        tokoSari.tambahJadwal(new JadwalPO("J01", hariIni.minusDays(1), hariIni.plusDays(7), hariIni.plusDays(8), 50));
        tokoRepo.simpan(tokoSari);

        auth.daftarkan(new Pelanggan("P01", "Budi", "username", "1234", "Jl. Mawar 1", "081234567890"));
        auth.daftarkan(sari);
    }
}