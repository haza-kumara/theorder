import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import javafx.application.Application;
import javafx.stage.Stage;
import model.JadwalPO;
import model.Kue;
import model.Makanan;
import model.Menu;
import model.Minuman;
import model.Pelanggan;
import model.Penjual;
import model.Toko;
import model.User;
import repository.PesananMemoryRepository;
import repository.PesananRepository;
import repository.TokoMemoryRepository;
import repository.TokoRepository;
import repository.UserFileRepository;
import repository.UserRepository;
import service.AuthService;
import service.DataAwal;
import service.PesananService;
import view.LoginFrame;
import view.UiStyle;

public class Main extends Application {

    private static final Path USER_STORAGE_PATH = Path.of("data", "users.dat");

    @Override
    public void start(Stage primaryStage) {
        UserRepository userRepo = new UserFileRepository(USER_STORAGE_PATH);
        AuthService authService = new AuthService(userRepo);
        TokoRepository tokoRepo = new TokoMemoryRepository();
        PesananRepository pesananRepo = new PesananMemoryRepository();
        PesananService pesananService = new PesananService(pesananRepo, tokoRepo);

        seedDemoDataIfNeeded(authService, userRepo, tokoRepo);

        // Bedakan prefix kode menu demo (MK = Makanan, MN = Minuman, KU = Kue) tanpa mengubah DataAwal.java
        for (Toko toko : tokoRepo.semua()) {
            normalizeDemoMenuCodes(toko);
        }

        // Pastikan generator ID user tidak bentrok dengan akun yang sudah tersimpan di disk
        UiStyle.syncIdCounter(authService.semuaUser());

        LoginFrame loginFrame = new LoginFrame(primaryStage, authService, tokoRepo, pesananService);
        primaryStage.setTitle("The Order — Pre-Order Kuliner");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(loginFrame.createScene());
        primaryStage.show();
    }

    static void seedDemoDataIfNeeded(AuthService authService, UserRepository userRepo, TokoRepository tokoRepo) {
        boolean hasDemoPelanggan = userRepo.existsByUsername("username");
        boolean hasDemoPenjual = userRepo.existsByUsername("sarisipenjual");

        if (!hasDemoPelanggan && !hasDemoPenjual) {
            DataAwal.isi(authService, tokoRepo);
            return;
        }

        if (!hasDemoPelanggan) {
            authService.daftarkan(new Pelanggan("P01", "Budi", "username", "1234", "Jl. Mawar 1", "081234567890"));
        }

        User penjualUser = userRepo.cariByUsername("sarisipenjual").orElse(null);
        Penjual sari;
        if (penjualUser instanceof Penjual existingPenjual) {
            sari = existingPenjual;
        } else {
            sari = new Penjual("S01", "Sari", "sarisipenjual", "12345");
            if (!hasDemoPenjual) {
                authService.daftarkan(sari);
            }
        }

        if (sari.getToko() == null && tokoRepo.cariByNama("Warung Makan Sari").isEmpty()) {
            Toko tokoSari = new Toko(
                "T01",
                "Warung Makan Sari",
                "Pangkalan Jati No. 1",
                "Warung makan dengan menu ayam geprek dan minuman segar",
                sari
            );
            sari.setToko(tokoSari);
            tokoSari.tambahMenu(new Makanan("MK01", "Ayam Geprek", 15000, "Normal"));
            tokoSari.tambahMenu(new Minuman("MN01", "Es Teh Manis", 5000, "Normal"));
            tokoSari.tambahMenu(new Kue("KU01", "Brownies", 12000, "Sedang", 3000));
            LocalDate hariIni = LocalDate.now();
            tokoSari.tambahJadwal(new JadwalPO("J01", hariIni.minusDays(1), hariIni.plusDays(7), hariIni.plusDays(8), 50));
            tokoRepo.simpan(tokoSari);
        }
    }

    private void normalizeDemoMenuCodes(Toko toko) {
        List<Menu> snapshot = toko.getDaftarMenu();
        for (Menu m : snapshot) {
            String expectedPrefix = UiStyle.menuPrefix(m.getKategori());
            if (!m.getIdMenu().startsWith(expectedPrefix)) {
                toko.hapusMenu(m.getIdMenu());
                String newId = UiStyle.nextMenuId(m.getKategori(), toko);
                if (m instanceof Makanan mk) {
                    toko.tambahMenu(new Makanan(newId, mk.getNama(), mk.getHarga(), mk.getPorsi()));
                } else if (m instanceof Minuman mn) {
                    toko.tambahMenu(new Minuman(newId, mn.getNama(), mn.getHarga(), mn.getSize()));
                } else if (m instanceof Kue ku) {
                    toko.tambahMenu(new Kue(newId, ku.getNama(), ku.getHarga(), ku.getUkuran(), ku.getBiayaTopping()));
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
