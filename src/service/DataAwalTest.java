package service;

import java.time.LocalDate;
import model.JadwalPO;
import model.Kue;
import model.Penjual;
import model.Toko;
import model.User;
import repository.TokoMemoryRepository;

public class DataAwalTest {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        TokoMemoryRepository tokoRepo = new TokoMemoryRepository();
        DataAwal.isi(auth, tokoRepo);

        User user = auth.login("sarisipenjual", "12345");
        assert user instanceof Penjual : "Login penjual harus mengembalikan Penjual";

        Penjual penjual = (Penjual) user;
        Toko toko = tokoRepo.cariByNama("Warung Makan Sari").orElseThrow();
        assert penjual == toko.getPenjual() : "Auth dan toko harus memakai objek Penjual sama";
        assert penjual.getToko() == toko : "Penjual harus terhubung ke tokonya";
        assert toko.getDaftarMenu().stream().anyMatch(menu -> menu instanceof Kue) : "Data awal harus punya Kue";
        JadwalPO jadwal = toko.getDaftarJadwal().getFirst();
        assert jadwal.isBuka(LocalDate.now()) : "Data awal harus punya jadwal PO aktif";
    }
}
