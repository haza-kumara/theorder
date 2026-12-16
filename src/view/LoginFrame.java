package view;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Pelanggan;
import model.Penjual;
import model.User;
import repository.TokoRepository;
import service.AuthService;
import service.PesananService;

public class LoginFrame {

    private final Stage stage;
    private final AuthService authService;
    private final TokoRepository tokoRepo;
    private final PesananService pesananService;

    private TextField loginUserField;
    private PasswordField loginPassField;
    private Components.NotificationBar notificationBar;
    private Runnable showRegisterAction;

    public LoginFrame(Stage stage, AuthService authService, TokoRepository tokoRepo, PesananService pesananService) {
        this.stage = stage;
        this.authService = authService;
        this.tokoRepo = tokoRepo;
        this.pesananService = pesananService;
    }

    public Scene createScene() {
        return createScene(1120, 720);
    }

    public Scene createScene(double width, double height) {
        VBox authCard = buildAuthCard();
        authCard.setMaxWidth(440);
        authCard.setPrefWidth(430);
        authCard.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane centerCanvas = new StackPane(authCard);
        centerCanvas.getStyleClass().add("app-bg");
        centerCanvas.setPadding(new Insets(28, 24, 28, 24));
        StackPane.setAlignment(authCard, Pos.CENTER);

        ScrollPane scrollPane = new ScrollPane(centerCanvas);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        StackPane root = new StackPane(scrollPane);
        root.getStyleClass().add("app-bg");

        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(UiStyle.getStylesheetDataUri());
        return scene;
    }

    /** Package-private helper for automated visual audit of the Register tab. */
    void switchToRegisterTab() {
        if (showRegisterAction != null) {
            showRegisterAction.run();
        }
    }

    private StackPane buildBrandHeader() {
        StackPane holder = new StackPane();
        holder.setAlignment(Pos.CENTER);
        holder.setPadding(new Insets(2, 0, 6, 0));

        Image heroImg = loadHeroImage();
        if (heroImg != null && !heroImg.isError() && heroImg.getWidth() > 0 && heroImg.getHeight() > 0) {
            ImageView imgView = new ImageView(heroImg);
            double w = heroImg.getWidth();
            double h = heroImg.getHeight();
            imgView.setViewport(new Rectangle2D(w * 0.14, h * 0.34, w * 0.72, h * 0.32));
            imgView.setFitWidth(210);
            imgView.setPreserveRatio(true);
            imgView.setSmooth(true);
            holder.getChildren().add(imgView);
        } else {
            HBox fallback = new HBox(10, Icons.brandMark(), label("The Order", "title-xl"));
            fallback.setAlignment(Pos.CENTER);
            holder.getChildren().add(fallback);
        }
        return holder;
    }

    private Image loadHeroImage() {
        String[] candidates = { "TheOrder.jpeg", "TheOrder.png", "login_hero.jpg" };
        for (String name : candidates) {
            try {
                URL resource = LoginFrame.class.getResource("/view/assets/" + name);
                if (resource != null) {
                    return new Image(resource.toExternalForm());
                }
                Path localPath = Path.of("src", "view", "assets", name);
                if (Files.exists(localPath)) {
                    return new Image(localPath.toUri().toString());
                }
            } catch (Exception ignored) {
                // Try next candidate
            }
        }
        return null;
    }

    private VBox buildAuthCard() {
        VBox card = new VBox(16);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(26, 28, 26, 28));

        StackPane brandHeader = buildBrandHeader();
        notificationBar = new Components.NotificationBar();

        // Concentric segmented switcher (outer 8px, pad 4px -> inner 4px)
        HBox segment = new HBox(4);
        segment.getStyleClass().add("segment-box");

        Button tabMasuk = Components.attachTactilePress(new Button("Masuk"));
        Button tabDaftar = Components.attachTactilePress(new Button("Daftar Akun"));
        tabMasuk.setMaxWidth(Double.MAX_VALUE);
        tabDaftar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tabMasuk, Priority.ALWAYS);
        HBox.setHgrow(tabDaftar, Priority.ALWAYS);
        segment.getChildren().addAll(tabMasuk, tabDaftar);

        StackPane formHolder = new StackPane();

        Runnable[] switchToLogin = new Runnable[1];
        VBox loginPane = buildLoginForm();
        VBox registerPane = buildRegisterForm((username, summaryMsg) -> {
            switchToLogin[0].run();
            loginUserField.setText(username);
            loginPassField.clear();
            loginPassField.requestFocus();
            notificationBar.showSuccess(summaryMsg);
        });

        switchToLogin[0] = () -> {
            tabMasuk.getStyleClass().setAll("segment-btn-active");
            tabDaftar.getStyleClass().setAll("segment-btn");
            formHolder.getChildren().setAll(loginPane);
        };

        showRegisterAction = () -> {
            notificationBar.hide();
            tabMasuk.getStyleClass().setAll("segment-btn");
            tabDaftar.getStyleClass().setAll("segment-btn-active");
            formHolder.getChildren().setAll(registerPane);
        };

        tabMasuk.setOnAction(e -> {
            notificationBar.hide();
            switchToLogin[0].run();
        });
        tabDaftar.setOnAction(e -> showRegisterAction.run());

        switchToLogin[0].run();

        card.getChildren().addAll(brandHeader, segment, notificationBar, formHolder);
        return card;
    }

    private VBox buildLoginForm() {
        VBox box = new VBox(16);

        VBox head = new VBox(4);
        Label title = label("Masuk ke akun", "title-lg");
        Label sub = label("Gunakan akun Pelanggan atau Penjual yang sudah terdaftar.", "muted");
        sub.setWrapText(true);
        sub.setMinHeight(Region.USE_PREF_SIZE);
        head.getChildren().addAll(title, sub);

        loginUserField = new TextField();
        loginUserField.setPromptText("Username");

        loginPassField = new PasswordField();
        loginPassField.setPromptText("Password");

        VBox fields = new VBox(12,
            Components.labeledField("Username", loginUserField),
            Components.labeledField("Password", loginPassField)
        );

        Button loginBtn = Components.button("Masuk", Icons.arrowRight(Icons.WHITE), "btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable doLogin = () -> {
            try {
                User user = authService.login(loginUserField.getText(), loginPassField.getText());
                if ("Penjual".equalsIgnoreCase(user.getRole())) {
                    Dashboard dashboard = new Dashboard(stage, (Penjual) user, authService, tokoRepo, pesananService);
                    stage.setScene(dashboard.createScene());
                } else if ("Pelanggan".equalsIgnoreCase(user.getRole())) {
                    KatalogFrame katalog = new KatalogFrame(stage, (Pelanggan) user, authService, tokoRepo, pesananService);
                    stage.setScene(katalog.createScene());
                } else {
                    UiStyle.showError("Role Tidak Dikenal", "Role user: " + user.getRole());
                }
            } catch (Exception ex) {
                UiStyle.showError("Login Gagal", ex.getMessage());
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        loginPassField.setOnAction(e -> doLogin.run());

        // Quiet inline demo fill strip
        VBox demoStrip = new VBox(8);
        Label demoLabel = label("Isi cepat akun demo", "muted");

        Button demoPelangganBtn = Components.button("Pelanggan · Budi", null, "btn-outline");
        demoPelangganBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(demoPelangganBtn, Priority.ALWAYS);
        demoPelangganBtn.setOnAction(e -> {
            loginUserField.setText("username");
            loginPassField.setText("1234");
            notificationBar.showInfo("Kredensial demo Pelanggan (username / 1234) telah diisi.");
        });

        Button demoPenjualBtn = Components.button("Penjual · Sari", null, "btn-outline");
        demoPenjualBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(demoPenjualBtn, Priority.ALWAYS);
        demoPenjualBtn.setOnAction(e -> {
            loginUserField.setText("sarisipenjual");
            loginPassField.setText("12345");
            notificationBar.showInfo("Kredensial demo Penjual (sarisipenjual / 12345) telah diisi.");
        });

        HBox demoRow = new HBox(8, demoPelangganBtn, demoPenjualBtn);
        demoStrip.getChildren().addAll(demoLabel, demoRow);

        box.getChildren().addAll(head, fields, loginBtn, new Separator(), demoStrip);
        return box;
    }

    @FunctionalInterface
    private interface RegistrationCallback {
        void onRegistered(String username, String summaryMessage);
    }

    private VBox buildRegisterForm(RegistrationCallback onSuccess) {
        VBox box = new VBox(12);

        VBox head = new VBox(4);
        Label title = label("Buat akun baru", "title-lg");
        Label sub = label("Pilih peran Pelanggan untuk memesan atau Penjual untuk membuka toko.", "muted");
        sub.setWrapText(true);
        sub.setMinHeight(Region.USE_PREF_SIZE);
        head.getChildren().addAll(title, sub);

        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton rbPelanggan = new RadioButton("Pelanggan");
        rbPelanggan.setToggleGroup(roleGroup);
        rbPelanggan.setSelected(true);
        RadioButton rbPenjual = new RadioButton("Penjual");
        rbPenjual.setToggleGroup(roleGroup);
        HBox roleRow = new HBox(20, rbPelanggan, rbPenjual);

        TextField namaField = new TextField();
        namaField.setPromptText("Nama lengkap");

        TextField userField = new TextField();
        userField.setPromptText("Username unik");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        TextField alamatField = new TextField();
        alamatField.setPromptText("Alamat domisili / pengiriman");

        TextField noHpField = new TextField();
        noHpField.setPromptText("081234567890");

        TextField saldoAwalField = new TextField("250000");
        saldoAwalField.setPromptText("250000");

        VBox pelangganExtras = new VBox(10,
            Components.labeledField("Alamat", alamatField),
            new HBox(10,
                grow(Components.labeledField("Nomor HP", noHpField)),
                grow(Components.labeledField("Saldo awal E-Wallet (Rp)", saldoAwalField))
            )
        );
        pelangganExtras.managedProperty().bind(pelangganExtras.visibleProperty());

        roleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) ->
            pelangganExtras.setVisible(rbPelanggan.isSelected())
        );

        Button submitBtn = Components.button("Buat Akun", Icons.check(Icons.WHITE), "btn-primary");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        submitBtn.setOnAction(e -> {
            try {
                String nama = namaField.getText();
                String username = userField.getText();
                String password = passField.getText();

                User newUser;
                String msg;
                if (rbPelanggan.isSelected()) {
                    double saldoAwal = parseSaldo(saldoAwalField.getText());
                    String id = UiStyle.nextId("P");
                    newUser = new Pelanggan(id, nama, username, password, alamatField.getText(), noHpField.getText());
                    authService.daftarkan(newUser);
                    UiStyle.registerWallet(newUser.getId(), saldoAwal);
                    msg = "Akun Pelanggan @" + newUser.getUsername() + " siap dipakai (saldo E-Wallet "
                        + UiStyle.formatRupiah(saldoAwal) + "). Silakan masuk.";
                } else {
                    String id = UiStyle.nextId("S");
                    newUser = new Penjual(id, nama, username, password);
                    authService.daftarkan(newUser);
                    msg = "Akun Penjual @" + newUser.getUsername() + " berhasil dibuat. Silakan masuk untuk menyiapkan toko.";
                }

                String registeredUsername = newUser.getUsername();
                namaField.clear();
                userField.clear();
                passField.clear();
                alamatField.clear();
                noHpField.clear();
                saldoAwalField.setText("250000");
                onSuccess.onRegistered(registeredUsername, msg);
            } catch (Exception ex) {
                UiStyle.showError("Pendaftaran Gagal", ex.getMessage());
            }
        });

        box.getChildren().addAll(
            head,
            Components.labeledField("Daftar sebagai", roleRow),
            Components.labeledField("Nama lengkap", namaField),
            new HBox(10,
                grow(Components.labeledField("Username", userField)),
                grow(Components.labeledField("Password", passField))
            ),
            pelangganExtras,
            submitBtn
        );
        return box;
    }

    private VBox grow(VBox node) {
        HBox.setHgrow(node, Priority.ALWAYS);
        return node;
    }

    private Label label(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().add(styleClass);
        return l;
    }

    private double parseSaldo(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 250_000;
        }
        try {
            double val = Double.parseDouble(text.trim());
            if (val < 0) {
                throw new IllegalArgumentException("Saldo awal E-Wallet tidak boleh negatif!");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Saldo awal E-Wallet harus berupa angka yang valid!");
        }
    }
}
