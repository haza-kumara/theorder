package view;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.ItemPesanan;
import model.JadwalPO;
import model.Kue;
import model.Makanan;
import model.Menu;
import model.Minuman;
import model.Penjual;
import model.Pesanan;
import model.StatusPesanan;
import model.Toko;
import repository.TokoRepository;
import service.AuthService;
import service.PesananService;

public class Dashboard {

    private final Stage stage;
    private final Penjual penjual;
    private final AuthService authService;
    private final TokoRepository tokoRepo;
    private final PesananService pesananService;

    private StackPane rootContainer;
    private Components.NotificationBar notificationBar;
    private String activeSection = "pesanan"; // "pesanan" | "menu" | "jadwal" | "info"
    private String statusFilter = "SEMUA";
    private String menuSearchQuery = "";

    private Menu editingMenu = null;
    private JadwalPO editingJadwal = null;
    private String pendingNoticeMessage = null;
    private String pendingNoticeType = null; // "success" | "error" | "info"

    public Dashboard(
            Stage stage,
            Penjual penjual,
            AuthService authService,
            TokoRepository tokoRepo,
            PesananService pesananService) {
        this.stage = stage;
        this.penjual = penjual;
        this.authService = authService;
        this.tokoRepo = tokoRepo;
        this.pesananService = pesananService;
    }

    public Scene createScene() {
        return createScene(1220, 760);
    }

    public Scene createScene(double width, double height) {
        rootContainer = new StackPane();
        rootContainer.getStyleClass().add("app-bg");

        renderRoot();

        Scene scene = new Scene(rootContainer, width, height);
        scene.getStylesheets().add(UiStyle.getStylesheetDataUri());
        return scene;
    }

    /** Package-private helpers for automated visual audit. */
    void selectSection(String section) {
        this.activeSection = section;
        this.editingMenu = null;
        this.editingJadwal = null;
        if (rootContainer != null) {
            renderRoot();
        }
    }

    void startEditMenu(Menu menu) {
        this.activeSection = "menu";
        this.editingMenu = menu;
        if (rootContainer != null) {
            renderRoot();
        }
    }

    private void setNotice(String type, String message) {
        this.pendingNoticeType = type;
        this.pendingNoticeMessage = message;
    }

    private void renderRoot() {
        if (penjual.getToko() == null) {
            rootContainer.getChildren().setAll(buildCreateStoreOnboarding());
        } else {
            rootContainer.getChildren().setAll(buildMainDashboard());
        }
    }

    // ==================== ONBOARDING: BUAT TOKO ====================
    private BorderPane buildCreateStoreOnboarding() {
        BorderPane pane = new BorderPane();
        pane.getStyleClass().add("app-bg");

        HBox topBar = new HBox(12);
        topBar.getStyleClass().add("topbar");
        topBar.setPadding(new Insets(0, 24, 0, 24));
        topBar.setMinHeight(56);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = label("The Order", "title-md");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label owner = label(penjual.getNama() + " · Penjual", "muted");
        Button logoutBtn = Components.button("Keluar", Icons.logout(Icons.MUTED), "btn-ghost");
        logoutBtn.setOnAction(e -> goToLogin());
        topBar.getChildren().addAll(Icons.brandMark(), title, sp, owner, logoutBtn);
        pane.setTop(topBar);

        VBox card = new VBox(16);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(28));
        card.setMaxWidth(480);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        HBox titleRow = new HBox(10, Icons.store(Icons.ACCENT), label("Siapkan toko Anda", "title-lg"));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label sub = new Label(
                "Lengkapi profil toko agar Anda dapat menambahkan katalog menu dan membuka jadwal batch PO.");
        sub.getStyleClass().add("muted");
        sub.setWrapText(true);

        TextField namaTokoField = new TextField();
        namaTokoField.setPromptText("Contoh: Dapur Nusantara");

        TextField alamatTokoField = new TextField();
        alamatTokoField.setPromptText("Contoh: Jl. Margonda Raya No. 10");

        TextArea deskripsiArea = new TextArea();
        deskripsiArea.setPromptText("Deskripsi singkat toko (opsional)");
        deskripsiArea.setPrefRowCount(3);
        deskripsiArea.setWrapText(true);

        Button createBtn = Components.button("Buat Toko", Icons.check(Icons.WHITE), "btn-primary");
        createBtn.setMaxWidth(Double.MAX_VALUE);

        createBtn.setOnAction(e -> {
            try {
                String namaToko = namaTokoField.getText();
                String alamatToko = alamatTokoField.getText();
                String deskripsi = deskripsiArea.getText();

                if (namaToko != null && tokoRepo.cariByNama(namaToko.trim()).isPresent()) {
                    UiStyle.showError("Nama Toko Sudah Dipakai", "Gunakan nama toko lain yang belum terdaftar.");
                    return;
                }

                Toko tokoBaru = new Toko(
                        UiStyle.nextId("T"),
                        namaToko == null ? "" : namaToko.trim(),
                        alamatToko == null ? "" : alamatToko.trim(),
                        deskripsi == null ? "" : deskripsi.trim(),
                        penjual);
                penjual.setToko(tokoBaru);
                tokoRepo.simpan(tokoBaru);

                activeSection = "menu";
                setNotice("success",
                        "Toko \"" + tokoBaru.getNamaToko() + "\" berhasil dibuat. Tambahkan menu pertama Anda.");
                renderRoot();
            } catch (Exception ex) {
                UiStyle.showError("Gagal Membuat Toko", ex.getMessage());
            }
        });

        card.getChildren().addAll(
                new VBox(6, titleRow, sub),
                Components.labeledField("Nama toko", namaTokoField),
                Components.labeledField("Alamat toko", alamatTokoField),
                Components.labeledField("Deskripsi (opsional)", deskripsiArea),
                createBtn);

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(24));
        pane.setCenter(center);
        return pane;
    }

    // ==================== MAIN SELLER SHELL ====================
    private BorderPane buildMainDashboard() {
        Toko toko = penjual.getToko();

        BorderPane layout = new BorderPane();
        layout.getStyleClass().add("app-bg");

        // Compact 224px Sidebar with unified 16px SVG icons & subtle active hairline
        VBox sidebar = new VBox(16);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(20, 14, 16, 14));
        sidebar.setPrefWidth(228);
        sidebar.setMinWidth(216);

        HBox storeHeader = new HBox(10);
        storeHeader.setAlignment(Pos.CENTER_LEFT);
        storeHeader.setPadding(new Insets(0, 4, 0, 4));
        VBox storeInfo = new VBox(2);
        Label storeName = new Label(toko.getNamaToko());
        storeName.getStyleClass().add("title-sm");
        storeName.setWrapText(true);
        Label ownerRole = new Label(penjual.getNama());
        ownerRole.getStyleClass().add("muted");
        storeInfo.getChildren().addAll(storeName, ownerRole);
        storeHeader.getChildren().addAll(Icons.brandMark(), storeInfo);

        int orderCount = pesananService.pesananMasuk(toko).size();
        int menuCount = toko.getDaftarMenu().size();
        int jadwalCount = toko.getDaftarJadwal().size();

        VBox nav = new VBox(4,
                navButton("Pesanan Masuk", "pesanan", orderCount),
                navButton("Kelola Menu", "menu", menuCount),
                navButton("Jadwal PO", "jadwal", jadwalCount),
                navButton("Info Toko", "info", -1));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = Components.button("Keluar", Icons.logout(Icons.MUTED), "btn-ghost");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setOnAction(e -> goToLogin());

        sidebar.getChildren().addAll(storeHeader, new Separator(), nav, spacer, new Separator(), logoutBtn);
        layout.setLeft(sidebar);

        // Right Main Workspace (purpose-built composition per section)
        notificationBar = new Components.NotificationBar();
        if (pendingNoticeMessage != null) {
            if ("error".equals(pendingNoticeType)) {
                notificationBar.showError(pendingNoticeMessage);
            } else if ("info".equals(pendingNoticeType)) {
                notificationBar.showInfo(pendingNoticeMessage);
            } else {
                notificationBar.showSuccess(pendingNoticeMessage);
            }
            pendingNoticeMessage = null;
            pendingNoticeType = null;
        }

        VBox mainContent = new VBox(16);
        mainContent.setPadding(new Insets(24, 28, 28, 28));
        mainContent.getChildren().add(notificationBar);

        switch (activeSection) {
            case "menu" -> mainContent.getChildren().add(buildKelolaMenuSection(toko));
            case "jadwal" -> mainContent.getChildren().add(buildJadwalSection(toko));
            case "info" -> mainContent.getChildren().add(buildInfoTokoSection(toko));
            default -> mainContent.getChildren().add(buildPesananMasukSection(toko));
        }

        ScrollPane scroll = new ScrollPane(mainContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        layout.setCenter(scroll);

        return layout;
    }

    private Button navButton(String text, String key, int count) {
        boolean active = key.equals(activeSection);
        String iconColor = active ? Icons.ACCENT_DARK : Icons.MUTED;
        Node icon = switch (key) {
            case "menu" -> Icons.menu(iconColor);
            case "jadwal" -> Icons.calendar(iconColor);
            case "info" -> Icons.store(iconColor);
            default -> Icons.orders(iconColor);
        };

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        Label textLbl = new Label(text);
        textLbl.setStyle(
                "-fx-text-fill: " + (active ? "#C73612" : "#3B4454") + "; -fx-font-weight: bold; -fx-font-size: 13px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().addAll(icon, textLbl, sp);

        if (count >= 0) {
            Label cnt = new Label(String.valueOf(count));
            cnt.getStyleClass().add("code-tag");
            if (active) {
                cnt.setStyle("-fx-text-fill: #C73612;");
            }
            row.getChildren().add(cnt);
        }

        Button btn = Components.attachTactilePress(new Button());
        btn.setGraphic(row);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().setAll(active ? "nav-btn-active" : "nav-btn");
        btn.setOnAction(e -> {
            activeSection = key;
            editingMenu = null;
            editingJadwal = null;
            renderRoot();
        });
        return btn;
    }

    // ==================== SECTION 1: PESANAN MASUK (FLOW 6) ====================
    private VBox buildPesananMasukSection(Toko toko) {
        VBox section = new VBox(16);

        VBox header = new VBox(2,
                label("Pesanan Masuk", "title-lg"),
                label("Kelola alur pesanan bertahap dari pembayaran hingga siap diambil.", "muted"));

        // Single Source of Metric Truth: compact 1-row hairline telemetry strip (ONLY
        // here!)
        List<Pesanan> allOrders = pesananService.pesananMasuk(toko);
        long activeCount = allOrders.stream()
                .filter(o -> o.getStatus() != StatusPesanan.SELESAI && o.getStatus() != StatusPesanan.DIBATALKAN)
                .count();
        double omzet = allOrders.stream()
                .filter(o -> o.getStatus() != StatusPesanan.DIBATALKAN)
                .mapToDouble(Pesanan::hitungTotal)
                .sum();
        int activeBatches = toko.getJadwalAktif(LocalDate.now()).size();

        HBox telemetry = new HBox(0);
        telemetry.getStyleClass().add("telemetry-strip");
        telemetry.setPadding(new Insets(14, 20, 14, 20));
        telemetry.setAlignment(Pos.CENTER_LEFT);
        telemetry.getChildren().addAll(
                telemetryCell("Pesanan aktif", String.valueOf(activeCount), "Menunggu proses / ambil"),
                verticalDivider(),
                telemetryCell("Estimasi omzet", UiStyle.formatRupiah(omzet), "Total pesanan non-batal"),
                verticalDivider(),
                telemetryCell("Batch PO aktif", activeBatches + " batch", "Buka hari ini"));

        // Unified status filter chips
        HBox filterBar = new HBox(6);
        List<String> filters = new ArrayList<>();
        filters.add("SEMUA");
        for (StatusPesanan st : StatusPesanan.values()) {
            filters.add(st.name());
        }
        for (String f : filters) {
            String text = "SEMUA".equals(f) ? "Semua" : UiStyle.statusLabel(StatusPesanan.valueOf(f));
            Button chip = Components.attachTactilePress(new Button(text));
            chip.getStyleClass().setAll(f.equals(statusFilter) ? "filter-chip-active" : "filter-chip");
            chip.setOnAction(e -> {
                statusFilter = f;
                renderRoot();
            });
            filterBar.getChildren().add(chip);
        }

        List<Pesanan> orders = new ArrayList<>(allOrders);
        Collections.reverse(orders);

        VBox listBox = new VBox(12);
        int shown = 0;
        for (Pesanan pesanan : orders) {
            if (!"SEMUA".equals(statusFilter) && !pesanan.getStatus().name().equals(statusFilter)) {
                continue;
            }
            listBox.getChildren().add(buildSellerOrderCard(pesanan));
            shown++;
        }

        if (shown == 0) {
            listBox.getChildren().add(Components.emptyState(
                    Icons.orders(Icons.MUTED),
                    "Belum ada pesanan pada filter ini",
                    "Pesanan yang di-checkout oleh pelanggan akan muncul otomatis di sini."));
        }

        section.getChildren().addAll(header, telemetry, filterBar, listBox);
        return section;
    }

    private VBox telemetryCell(String labelText, String value, String sub) {
        VBox cell = new VBox(2);
        HBox.setHgrow(cell, Priority.ALWAYS);
        cell.setPadding(new Insets(0, 16, 0, 16));
        Label l = label(labelText, "muted");
        Label v = label(value, "metric-val");
        Label s = label(sub, "muted");
        cell.getChildren().addAll(l, v, s);
        return cell;
    }

    private Separator verticalDivider() {
        Separator s = new Separator(Orientation.VERTICAL);
        s.setMaxHeight(46);
        return s;
    }

    private VBox buildSellerOrderCard(Pesanan pesanan) {
        VBox card = new VBox(12);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(16, 20, 16, 20));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label idLbl = new Label(pesanan.getIdPesanan());
        idLbl.getStyleClass().addAll("mono", "title-md");

        Label custLbl = new Label(
                pesanan.getPelanggan().getNama()
                        + " · " + pesanan.getPelanggan().getNoHp()
                        + " · " + pesanan.getPelanggan().getAlamat());
        custLbl.getStyleClass().add("muted");
        custLbl.setWrapText(true);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        top.getChildren().addAll(idLbl, custLbl, sp, UiStyle.createStatusBadge(pesanan.getStatus()));

        HBox batchRow = new HBox(6,
                Icons.calendar(Icons.MUTED),
                label("Batch " + pesanan.getJadwal().getIdJadwal()
                        + " · Ambil " + UiStyle.formatDate(pesanan.getJadwal().getTanggalAmbil()), "body-text"));
        batchRow.setAlignment(Pos.CENTER_LEFT);

        VBox itemsBox = new VBox(5);
        for (ItemPesanan item : pesanan.getDaftarItem()) {
            HBox iRow = new HBox(10);
            iRow.setAlignment(Pos.CENTER_LEFT);
            Label qty = new Label(item.getJumlah() + "x");
            qty.getStyleClass().add("code-tag");
            qty.setMinWidth(30);
            Label name = new Label(item.getMenu().getNama());
            name.getStyleClass().add("body-text");
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);
            Label sub = new Label(UiStyle.formatRupiah(item.hitungSubtotal()));
            sub.getStyleClass().addAll("mono", "title-sm");
            iRow.getChildren().addAll(qty, name, sub);
            itemsBox.getChildren().add(iRow);
        }

        HBox bottom = new HBox(10);
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label totalLbl = new Label(UiStyle.formatRupiah(pesanan.hitungTotal()));
        totalLbl.getStyleClass().add("price-accent");

        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        // 1-to-3 Rule: 1 clear primary step button + compact secondary status selector
        HBox controls = new HBox(8);
        controls.setAlignment(Pos.CENTER_RIGHT);

        StatusPesanan nextStep = getNextProgressStatus(pesanan.getStatus());
        if (nextStep != null) {
            Button nextBtn = Components.button(
                    "Lanjut: " + UiStyle.statusLabel(nextStep),
                    Icons.arrowRight(Icons.WHITE),
                    "btn-primary");
            nextBtn.setOnAction(e -> applyStatusChange(pesanan, nextStep));
            controls.getChildren().add(nextBtn);
        }

        ComboBox<StatusPesanan> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(StatusPesanan.values());
        statusCombo.setValue(pesanan.getStatus());

        Button saveStatusBtn = Components.button("Simpan", null, "btn-outline");
        saveStatusBtn.setOnAction(e -> applyStatusChange(pesanan, statusCombo.getValue()));

        controls.getChildren().addAll(statusCombo, saveStatusBtn);
        bottom.getChildren().addAll(totalLbl, sp2, controls);

        card.getChildren().addAll(top, batchRow, new Separator(), itemsBox, new Separator(), bottom);
        return card;
    }

    private StatusPesanan getNextProgressStatus(StatusPesanan current) {
        return switch (current) {
            case MENUNGGU_PEMBAYARAN -> StatusPesanan.DIBAYAR;
            case DIBAYAR -> StatusPesanan.DIPROSES;
            case DIPROSES -> StatusPesanan.SIAP_DIAMBIL;
            case SIAP_DIAMBIL -> StatusPesanan.SELESAI;
            case SELESAI, DIBATALKAN -> null;
        };
    }

    private void applyStatusChange(Pesanan pesanan, StatusPesanan statusBaru) {
        try {
            pesananService.ubahStatus(pesanan.getIdPesanan(), statusBaru);
            setNotice("success", "Status " + pesanan.getIdPesanan() + " diperbarui menjadi "
                    + UiStyle.statusLabel(statusBaru) + ".");
            renderRoot();
        } catch (Exception ex) {
            notificationBar.showError("Gagal mengubah status: " + ex.getMessage());
        }
    }

    // ==================== SECTION 2: KELOLA MENU (REVISI #2 & #4)
    // ====================
    private VBox buildKelolaMenuSection(Toko toko) {
        VBox section = new VBox(16);

        // Page Header with unified search on right
        HBox pageHead = new HBox(12);
        pageHead.setAlignment(Pos.CENTER_LEFT);
        VBox titles = new VBox(2,
                label("Kelola Menu", "title-lg"),
                label("Kode otomatis dibedakan menurut kategori: MK (Makanan), MN (Minuman), KU (Kue).", "muted"));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        HBox searchBox = new HBox(6);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        StackPane searchWrap = new StackPane();
        searchWrap.setPrefWidth(220);
        TextField searchField = new TextField(menuSearchQuery);
        searchField.setPromptText("Cari kode atau nama...");
        searchField.getStyleClass().add("search-field");
        Node sIcon = Icons.search(Icons.MUTED);
        StackPane.setAlignment(sIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(sIcon, new Insets(0, 0, 0, 10));
        searchWrap.getChildren().addAll(searchField, sIcon);

        Button searchBtn = Components.button("Cari", null, "btn-outline");
        searchBtn.setOnAction(e -> {
            menuSearchQuery = searchField.getText() == null ? "" : searchField.getText().trim();
            renderRoot();
        });
        searchField.setOnAction(e -> searchBtn.fire());
        searchBox.getChildren().addAll(searchWrap, searchBtn);

        pageHead.getChildren().addAll(titles, sp, searchBox);

        // 2-pane workspace: Left tabular directory | Right editor panel
        HBox split = new HBox(20);
        split.setAlignment(Pos.TOP_LEFT);

        VBox directory = new VBox(0);
        directory.getStyleClass().add("surface");
        directory.setMaxHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(directory, Priority.ALWAYS);

        // Directory column header
        HBox tableHead = new HBox(12);
        tableHead.setPadding(new Insets(12, 16, 12, 16));
        tableHead.setStyle("-fx-background-color: #FAF9F6; -fx-background-radius: 12 12 0 0;");
        Label hCode = label("Kode", "field-label");
        hCode.setMinWidth(60);
        Label hName = label("Menu & Spesifikasi", "field-label");
        hName.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(hName, Priority.ALWAYS);
        Label hPrice = label("Harga", "field-label");
        hPrice.setMinWidth(95);
        hPrice.setAlignment(Pos.CENTER_RIGHT);
        Label hAct = label("Aksi", "field-label");
        hAct.setMinWidth(104);
        hAct.setAlignment(Pos.CENTER_RIGHT);
        tableHead.getChildren().addAll(hCode, hName, hPrice, hAct);
        directory.getChildren().addAll(tableHead, new Separator());

        List<Menu> menus = toko.getDaftarMenu();
        Menu exactById = menuSearchQuery.isEmpty() ? null : toko.cariMenu(menuSearchQuery);

        List<Menu> filtered = new ArrayList<>();
        for (Menu m : menus) {
            boolean matches = menuSearchQuery.isEmpty()
                    || (exactById != null && exactById == m)
                    || m.getNama().toLowerCase().contains(menuSearchQuery.toLowerCase())
                    || m.getIdMenu().equalsIgnoreCase(menuSearchQuery);
            if (matches) {
                filtered.add(m);
            }
        }

        if (filtered.isEmpty()) {
            VBox empty = new VBox(6);
            empty.setPadding(new Insets(32));
            empty.setAlignment(Pos.CENTER);
            empty.getChildren().addAll(
                    Icons.menu(Icons.MUTED),
                    label("Tidak ada menu ditemukan", "title-sm"),
                    label("Tambahkan menu baru di panel kanan atau reset pencarian.", "muted"));
            directory.getChildren().add(empty);
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                directory.getChildren().add(buildSellerMenuRow(toko, filtered.get(i)));
                if (i < filtered.size() - 1) {
                    directory.getChildren().add(new Separator());
                }
            }
        }

        VBox formCard = buildAddOrEditMenuForm(toko);
        formCard.setPrefWidth(340);
        formCard.setMinWidth(320);
        formCard.setMaxHeight(Region.USE_PREF_SIZE);

        split.getChildren().addAll(directory, formCard);
        section.getChildren().addAll(pageHead, split);
        return section;
    }

    private HBox buildSellerMenuRow(Toko toko, Menu menu) {
        boolean isEditing = editingMenu != null && editingMenu.getIdMenu().equals(menu.getIdMenu());
        HBox row = new HBox(12);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        if (isEditing) {
            row.setStyle("-fx-background-color: #FFF3EF;");
        }

        HBox codeCol = new HBox(6, Components.statusDot(UiStyle.categoryDotColor(menu.getKategori())),
                label(menu.getIdMenu(), "code-tag"));
        codeCol.setAlignment(Pos.CENTER_LEFT);
        codeCol.setMinWidth(60);

        VBox nameCol = new VBox(2);
        HBox.setHgrow(nameCol, Priority.ALWAYS);
        Label name = label(menu.getNama(), "title-sm");

        String spec;
        if (menu instanceof Makanan m) {
            spec = "Makanan · Porsi " + m.getPorsi() + " · Diskon 10% (≥10)";
        } else if (menu instanceof Minuman d) {
            spec = "Minuman · Ukuran " + d.getSize();
        } else if (menu instanceof Kue k) {
            spec = "Kue · Ukuran " + k.getUkuran() + " · Topping +" + UiStyle.formatRupiah(k.getBiayaTopping());
        } else {
            spec = menu.getKategori();
        }
        Label specLbl = label(spec, "muted");
        specLbl.setWrapText(true);
        nameCol.getChildren().addAll(name, specLbl);

        Label priceLbl = new Label(UiStyle.formatRupiah(menu.getHarga()));
        priceLbl.getStyleClass().addAll("mono", "title-sm");
        priceLbl.setMinWidth(95);
        priceLbl.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = Components.button("Edit", Icons.edit(Icons.ACCENT_DARK), "btn-secondary");
        editBtn.setPadding(new Insets(5, 10, 5, 10));
        editBtn.setOnAction(e -> {
            editingMenu = menu;
            renderRoot();
        });

        Button delBtn = Components.iconButton(Icons.trash(Icons.CRIMSON), "Hapus menu " + menu.getNama(), "btn-danger");
        delBtn.setOnAction(e -> {
            if (UiStyle.showConfirm("Hapus Menu",
                    "Hapus menu \"" + menu.getNama() + "\" (" + menu.getIdMenu() + ")?")) {
                if (editingMenu != null && editingMenu.getIdMenu().equals(menu.getIdMenu())) {
                    editingMenu = null;
                }
                toko.hapusMenu(menu.getIdMenu());
                setNotice("info", "Menu \"" + menu.getNama() + "\" telah dihapus.");
                renderRoot();
            }
        });

        HBox actions = new HBox(6, editBtn, delBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setMinWidth(104);

        row.getChildren().addAll(codeCol, nameCol, priceLbl, actions);
        return row;
    }

    private VBox buildAddOrEditMenuForm(Toko toko) {
        boolean isEdit = editingMenu != null;
        VBox card = new VBox(12);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(18));

        VBox head = new VBox(2,
                label(isEdit ? "Edit Menu · " + editingMenu.getIdMenu() : "Tambah Menu", "title-md"),
                label(isEdit ? "Perbarui detail menu lalu simpan." : "Field menyesuaikan kategori yang dipilih.",
                        "muted"));

        ComboBox<String> kategoriCombo = new ComboBox<>();
        kategoriCombo.getItems().addAll("Makanan", "Minuman", "Kue");
        kategoriCombo.setValue(isEdit ? editingMenu.getKategori() : "Makanan");
        kategoriCombo.setDisable(isEdit);
        kategoriCombo.setMaxWidth(Double.MAX_VALUE);

        TextField idField = new TextField(isEdit ? editingMenu.getIdMenu() : UiStyle.nextMenuId("Makanan", toko));
        idField.setDisable(isEdit);
        idField.getStyleClass().add("mono");

        TextField namaField = new TextField(isEdit ? editingMenu.getNama() : "");
        namaField.setPromptText("Contoh: Nasi Bakar Ayam");

        TextField hargaField = new TextField(isEdit ? String.valueOf(Math.round(editingMenu.getHarga())) : "");
        hargaField.setPromptText("20000");

        ComboBox<String> porsiCombo = new ComboBox<>();
        porsiCombo.getItems().addAll("Hemat", "Normal", "Jumbo");
        porsiCombo.setEditable(true);
        porsiCombo.setValue((isEdit && editingMenu instanceof Makanan m) ? m.getPorsi() : "Normal");
        porsiCombo.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> sizeCombo = new ComboBox<>();
        sizeCombo.getItems().addAll("Small", "Medium", "Large", "Normal");
        sizeCombo.setEditable(true);
        sizeCombo.setValue((isEdit && editingMenu instanceof Minuman d) ? d.getSize() : "Medium");
        sizeCombo.setMaxWidth(Double.MAX_VALUE);

        TextField ukuranField = new TextField((isEdit && editingMenu instanceof Kue k) ? k.getUkuran() : "20x20 cm");
        ukuranField.setPromptText("18 cm / 20x20 cm");
        TextField toppingField = new TextField(
                (isEdit && editingMenu instanceof Kue k) ? String.valueOf(Math.round(k.getBiayaTopping())) : "0");
        toppingField.setPromptText("0");

        VBox dynamicBox = new VBox(10);
        dynamicBox.getStyleClass().add("well");
        dynamicBox.setPadding(new Insets(12));

        Runnable updateDynamicFields = () -> {
            dynamicBox.getChildren().clear();
            String cat = kategoriCombo.getValue();
            if (!isEdit) {
                idField.setText(UiStyle.nextMenuId(cat, toko));
            }
            if ("Makanan".equals(cat)) {
                dynamicBox.getChildren().addAll(
                        Components.labeledField("Porsi standar", porsiCombo),
                        label("Diskon 10% berlaku otomatis jika dipesan ≥ 10 pcs.", "muted"));
            } else if ("Minuman".equals(cat)) {
                dynamicBox.getChildren().add(Components.labeledField("Ukuran standar", sizeCombo));
            } else {
                dynamicBox.getChildren().addAll(
                        Components.labeledField("Ukuran kue", ukuranField),
                        Components.labeledField("Biaya topping (Rp)", toppingField));
            }
        };
        kategoriCombo.setOnAction(e -> updateDynamicFields.run());
        updateDynamicFields.run();

        Button submitBtn = Components.button(
                isEdit ? "Simpan Perubahan" : "Simpan Menu",
                isEdit ? Icons.check(Icons.WHITE) : Icons.plus(Icons.WHITE),
                "btn-primary");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        submitBtn.setOnAction(e -> {
            try {
                String nama = namaField.getText() == null ? "" : namaField.getText().trim();
                double harga = parseDoubleField(hargaField.getText(), "Harga harus berupa angka yang valid!");

                if (isEdit) {
                    editingMenu.setNama(nama);
                    editingMenu.setHarga(harga);
                    if (editingMenu instanceof Makanan m) {
                        String porsi = porsiCombo.getEditor().getText() != null
                                && !porsiCombo.getEditor().getText().isBlank()
                                        ? porsiCombo.getEditor().getText().trim()
                                        : porsiCombo.getValue();
                        m.setPorsi(porsi);
                    } else if (editingMenu instanceof Minuman d) {
                        String size = sizeCombo.getEditor().getText() != null
                                && !sizeCombo.getEditor().getText().isBlank()
                                        ? sizeCombo.getEditor().getText().trim()
                                        : sizeCombo.getValue();
                        d.setSize(size);
                    } else if (editingMenu instanceof Kue k) {
                        double topping = parseDoubleField(toppingField.getText(), "Biaya topping harus berupa angka!");
                        k.setUkuran(ukuranField.getText());
                        k.setBiayaTopping(topping);
                    }
                    String editedName = editingMenu.getNama();
                    editingMenu = null;
                    setNotice("success", "Perubahan menu \"" + editedName + "\" berhasil disimpan.");
                    renderRoot();
                    return;
                }

                String idMenu = idField.getText() == null ? "" : idField.getText().trim();
                if (toko.cariMenu(idMenu) != null) {
                    notificationBar.showError("Kode menu \"" + idMenu + "\" sudah digunakan di toko ini.");
                    return;
                }

                String cat = kategoriCombo.getValue();
                Menu menuBaru;
                if ("Makanan".equals(cat)) {
                    String porsi = porsiCombo.getEditor().getText() != null
                            && !porsiCombo.getEditor().getText().isBlank()
                                    ? porsiCombo.getEditor().getText().trim()
                                    : porsiCombo.getValue();
                    menuBaru = new Makanan(idMenu, nama, harga, porsi);
                } else if ("Minuman".equals(cat)) {
                    String size = sizeCombo.getEditor().getText() != null && !sizeCombo.getEditor().getText().isBlank()
                            ? sizeCombo.getEditor().getText().trim()
                            : sizeCombo.getValue();
                    menuBaru = new Minuman(idMenu, nama, harga, size);
                } else {
                    double topping = parseDoubleField(toppingField.getText(), "Biaya topping harus berupa angka!");
                    menuBaru = new Kue(idMenu, nama, harga, ukuranField.getText(), topping);
                }

                toko.tambahMenu(menuBaru);
                setNotice("success", "Menu \"" + menuBaru.getNama() + "\" (" + menuBaru.getIdMenu() + ") ditambahkan.");
                renderRoot();
            } catch (Exception ex) {
                notificationBar.showError(ex.getMessage());
            }
        });

        HBox catAndId = new HBox(10,
                grow(Components.labeledField("Kategori", kategoriCombo)),
                Components.labeledField("Kode", idField));
        idField.setPrefWidth(88);

        card.getChildren().addAll(
                head,
                new Separator(),
                catAndId,
                Components.labeledField("Nama menu", namaField),
                Components.labeledField("Harga (Rp)", hargaField),
                dynamicBox,
                submitBtn);

        if (isEdit) {
            Button cancelBtn = Components.button("Batal Edit", null, "btn-outline");
            cancelBtn.setMaxWidth(Double.MAX_VALUE);
            cancelBtn.setOnAction(e -> {
                editingMenu = null;
                renderRoot();
            });
            card.getChildren().add(cancelBtn);
        }

        return card;
    }

    // ==================== SECTION 3: JADWAL PO (REVISI #1) ====================
    private VBox buildJadwalSection(Toko toko) {
        VBox section = new VBox(16);

        VBox pageHead = new VBox(2,
                label("Jadwal PO", "title-lg"),
                label("Atur periode buka, tutup, tanggal ambil, dan batas kuota per batch Pre-Order.", "muted"));

        HBox split = new HBox(20);
        split.setAlignment(Pos.TOP_LEFT);

        VBox listBox = new VBox(12);
        HBox.setHgrow(listBox, Priority.ALWAYS);

        List<Pesanan> semuaPesananToko = pesananService.pesananMasuk(toko);
        List<JadwalPO> jadwalList = toko.getDaftarJadwal();
        if (jadwalList.isEmpty()) {
            listBox.getChildren().add(Components.emptyState(
                    Icons.calendar(Icons.MUTED),
                    "Belum ada jadwal PO",
                    "Buat batch jadwal PO baru di panel kanan agar pelanggan dapat mulai memesan."));
        } else {
            LocalDate today = LocalDate.now();
            for (JadwalPO j : jadwalList) {
                boolean open = j.isBuka(today);
                boolean full = j.sisaKuota() <= 0;
                boolean isEditing = editingJadwal != null && editingJadwal.getIdJadwal().equals(j.getIdJadwal());
                long orderCount = semuaPesananToko.stream()
                        .filter(p -> p.getJadwal().getIdJadwal().equals(j.getIdJadwal()))
                        .count();

                VBox jCard = new VBox(10);
                jCard.getStyleClass().setAll(isEditing ? "surface-selected" : "surface");
                jCard.setPadding(new Insets(16, 18, 16, 18));

                HBox top = new HBox(8);
                top.setAlignment(Pos.CENTER_LEFT);
                String dotColor = (!open || full) ? Icons.CRIMSON : Icons.FOREST;
                Label idLbl = new Label("Batch " + j.getIdJadwal());
                idLbl.getStyleClass().addAll("mono", "title-md");
                Label ordLbl = UiStyle.createBadge(orderCount + " pesanan", "badge-cobalt");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Label stateLbl = UiStyle.createBadge(
                        !open ? "Tutup" : (full ? "Kuota Penuh" : "Buka Hari Ini"),
                        (!open || full) ? "badge-crimson" : "badge-forest");
                top.getChildren().addAll(Components.statusDot(dotColor), idLbl, ordLbl, sp, stateLbl);

                HBox dates = new HBox(20,
                        dateMeta("Buka", UiStyle.formatDate(j.getTanggalBuka())),
                        dateMeta("Tutup", UiStyle.formatDate(j.getTanggalTutup())),
                        dateMeta("Ambil", UiStyle.formatDate(j.getTanggalAmbil())));

                double pct = j.getKuota() > 0 ? Math.min(1.0, (double) j.getKuotaTerpakai() / j.getKuota()) : 1.0;
                ProgressBar bar = new ProgressBar(pct);
                bar.setMaxWidth(Double.MAX_VALUE);
                if (!open || full) {
                    bar.getStyleClass().add("progress-bar-full");
                } else if (pct >= 0.75) {
                    bar.getStyleClass().add("progress-bar-warn");
                }

                HBox bottom = new HBox(8);
                bottom.setAlignment(Pos.CENTER_LEFT);
                Label quotaLbl = new Label("Kuota terpakai " + j.getKuotaTerpakai() + " / " + j.getKuota() + " (sisa "
                        + j.sisaKuota() + ")");
                quotaLbl.getStyleClass().add("code-tag");
                Region sp2 = new Region();
                HBox.setHgrow(sp2, Priority.ALWAYS);

                Button editBtn = Components.button("Edit", Icons.edit(Icons.ACCENT_DARK), "btn-secondary");
                editBtn.setPadding(new Insets(5, 10, 5, 10));
                editBtn.setOnAction(e -> {
                    editingJadwal = j;
                    renderRoot();
                });

                Button delBtn = Components.iconButton(Icons.trash(Icons.CRIMSON), "Hapus batch " + j.getIdJadwal(),
                        "btn-danger");
                delBtn.setOnAction(e -> {
                    if (j.getKuotaTerpakai() > 0 || orderCount > 0) {
                        notificationBar.showError(
                                "Batch " + j.getIdJadwal() + " sudah memiliki " + orderCount
                                        + " pesanan / kuota terpakai. Gunakan Edit untuk menyesuaikan.");
                        return;
                    }
                    if (UiStyle.showConfirm("Hapus Jadwal PO", "Hapus jadwal PO Batch " + j.getIdJadwal() + "?")) {
                        if (editingJadwal != null && editingJadwal.getIdJadwal().equals(j.getIdJadwal())) {
                            editingJadwal = null;
                        }
                        toko.hapusJadwal(j.getIdJadwal());
                        setNotice("info", "Batch " + j.getIdJadwal() + " berhasil dihapus.");
                        renderRoot();
                    }
                });

                bottom.getChildren().addAll(quotaLbl, sp2, editBtn, delBtn);
                jCard.getChildren().addAll(top, dates, bar, bottom);
                listBox.getChildren().add(jCard);
            }
        }

        // Right: Create / Edit JadwalPO panel
        boolean isEdit = editingJadwal != null;
        VBox formCard = new VBox(12);
        formCard.getStyleClass().add("surface");
        formCard.setPadding(new Insets(18));
        formCard.setPrefWidth(340);
        formCard.setMinWidth(320);
        formCard.setMaxHeight(Region.USE_PREF_SIZE);

        VBox fHead = new VBox(2,
                label(isEdit ? "Edit Jadwal · " + editingJadwal.getIdJadwal() : "Buat Jadwal PO", "title-md"),
                label(isEdit
                        ? "Kuota baru minimal " + editingJadwal.getKuotaTerpakai() + " (sudah terpakai)."
                        : "Urutan wajib: buka ≤ tutup ≤ ambil.", "muted"));

        TextField idField = new TextField(isEdit ? editingJadwal.getIdJadwal() : UiStyle.nextJadwalId(toko));
        idField.setDisable(isEdit);
        idField.getStyleClass().add("mono");

        DatePicker bukaPicker = new DatePicker(isEdit ? editingJadwal.getTanggalBuka() : LocalDate.now());
        bukaPicker.setMaxWidth(Double.MAX_VALUE);
        DatePicker tutupPicker = new DatePicker(isEdit ? editingJadwal.getTanggalTutup() : LocalDate.now().plusDays(3));
        tutupPicker.setMaxWidth(Double.MAX_VALUE);
        DatePicker ambilPicker = new DatePicker(isEdit ? editingJadwal.getTanggalAmbil() : LocalDate.now().plusDays(5));
        ambilPicker.setMaxWidth(Double.MAX_VALUE);

        TextField kuotaField = new TextField(isEdit ? String.valueOf(editingJadwal.getKuota()) : "20");
        kuotaField.setPromptText("20");

        Button saveBtn = Components.button(
                isEdit ? "Simpan Perubahan" : "Simpan Jadwal PO",
                isEdit ? Icons.check(Icons.WHITE) : Icons.plus(Icons.WHITE),
                "btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> {
            try {
                int kuota = parseIntField(kuotaField.getText(), "Kuota harus berupa bilangan bulat!");
                if (isEdit) {
                    editingJadwal.updateJadwal(bukaPicker.getValue(), tutupPicker.getValue(), ambilPicker.getValue(),
                            kuota);
                    String idEdited = editingJadwal.getIdJadwal();
                    editingJadwal = null;
                    setNotice("success", "Perubahan pada Batch " + idEdited + " berhasil disimpan.");
                    renderRoot();
                    return;
                }

                String idJadwal = idField.getText() == null ? "" : idField.getText().trim();
                if (toko.cariJadwal(idJadwal) != null) {
                    notificationBar.showError("ID jadwal \"" + idJadwal + "\" sudah ada di toko ini.");
                    return;
                }

                JadwalPO jadwal = new JadwalPO(
                        idJadwal,
                        bukaPicker.getValue(),
                        tutupPicker.getValue(),
                        ambilPicker.getValue(),
                        kuota);
                toko.tambahJadwal(jadwal);
                setNotice("success", "Batch " + jadwal.getIdJadwal() + " dengan kuota " + kuota + " berhasil dibuka.");
                renderRoot();
            } catch (Exception ex) {
                notificationBar.showError(ex.getMessage());
            }
        });

        formCard.getChildren().addAll(
                fHead,
                new Separator(),
                Components.labeledField("ID jadwal", idField),
                Components.labeledField("Tanggal buka", bukaPicker),
                Components.labeledField("Tanggal tutup", tutupPicker),
                Components.labeledField("Tanggal ambil", ambilPicker),
                Components.labeledField("Kuota total (item)", kuotaField),
                saveBtn);

        if (isEdit) {
            Button cancelBtn = Components.button("Batal Edit", null, "btn-outline");
            cancelBtn.setMaxWidth(Double.MAX_VALUE);
            cancelBtn.setOnAction(e -> {
                editingJadwal = null;
                renderRoot();
            });
            formCard.getChildren().add(cancelBtn);
        }

        split.getChildren().addAll(listBox, formCard);
        section.getChildren().addAll(pageHead, split);
        return section;
    }

    private VBox dateMeta(String caption, String value) {
        return new VBox(2, label(caption, "muted"), label(value, "title-sm"));
    }

    // ==================== SECTION 4: INFO TOKO ====================
    private VBox buildInfoTokoSection(Toko toko) {
        VBox wrapper = new VBox(16);
        wrapper.setMaxWidth(680);

        VBox header = new VBox(2,
                label("Info Toko", "title-lg"),
                label("Profil toko yang tampil pada halaman katalog pelanggan.", "muted"));

        VBox sheet = new VBox(0);
        sheet.getStyleClass().add("surface");

        sheet.getChildren().addAll(
                infoRow("ID toko", toko.getIdToko(), true),
                new Separator(),
                infoRow("Nama toko", toko.getNamaToko(), false),
                new Separator(),
                infoRow("Alamat toko", toko.getAlamatToko(), false),
                new Separator(),
                infoRow("Deskripsi", toko.getDeskripsi().isBlank() ? "-" : toko.getDeskripsi(), false),
                new Separator(),
                infoRow("Pemilik", penjual.getNama() + " (@" + penjual.getUsername() + ")", false));

        wrapper.getChildren().addAll(header, sheet);
        return wrapper;
    }

    private HBox infoRow(String key, String val, boolean mono) {
        HBox row = new HBox(16);
        row.setPadding(new Insets(14, 20, 14, 20));
        row.setAlignment(Pos.CENTER_LEFT);
        Label k = label(key, "muted");
        k.setMinWidth(140);
        Label v = new Label(val);
        v.getStyleClass().add(mono ? "code-tag" : "title-sm");
        v.setWrapText(true);
        HBox.setHgrow(v, Priority.ALWAYS);
        row.getChildren().addAll(k, v);
        return row;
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

    private double parseDoubleField(String text, String errMsg) {
        try {
            return Double.parseDouble(text == null ? "" : text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private int parseIntField(String text, String errMsg) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private void goToLogin() {
        LoginFrame loginFrame = new LoginFrame(stage, authService, tokoRepo, pesananService);
        stage.setScene(loginFrame.createScene());
    }}

    
            
            
            
            
            

    
    
        
    

    

    
    
            
    
        
        
    
    

    