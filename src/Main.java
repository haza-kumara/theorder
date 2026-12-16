import java.util.List;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Kue;
import model.Makanan;
import model.Menu;
import model.Minuman;
import model.Toko;
import repository.PesananMemoryRepository;
import repository.PesananRepository;
import repository.TokoMemoryRepository;
import repository.TokoRepository;
import service.AuthService;
import service.DataAwal;
import service.PesananService;
import view.LoginFrame;
import view.UiStyle;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        AuthService authService = new AuthService();
        TokoRepository tokoRepo = new TokoMemoryRepository();
        PesananRepository pesananRepo = new PesananMemoryRepository();
        PesananService pesananService = new PesananService(pesananRepo, tokoRepo);

        DataAwal.isi(authService, tokoRepo);

        // Bedakan prefix kode menu demo (MK = Makanan, MN = Minuman, KU = Kue) tanpa mengubah DataAwal.java
        for (Toko toko : tokoRepo.semua()) {
            normalizeDemoMenuCodes(toko);
        }

        LoginFrame loginFrame = new LoginFrame(primaryStage, authService, tokoRepo, pesananService);
        primaryStage.setTitle("The Order — Pre-Order Kuliner");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(loginFrame.createScene());
        primaryStage.show();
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
