package view;

import exception.KuotaPenuhException;
import exception.SaldoTidakCukupException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.ItemPesanan;
import model.JadwalPO;
import model.Keranjang;
import model.Kue;
import model.Makanan;
import model.Menu;
import model.Minuman;
import model.Pelanggan;
import model.Pesanan;
import model.StatusPesanan;
import model.Toko;
import payment.Pembayaran;
import payment.PembayaranEWallet;
import repository.TokoRepository;
import service.AuthService;
import service.PesananService;

public class KatalogFrame {

    private final Stage stage;
    private final Pelanggan pelanggan;
    private final AuthService authService;
    private final TokoRepository tokoRepo;
    private final PesananService pesananService;

    private String activeTab = "katalog"; // "katalog" | "riwayat"
    private Toko selectedToko;
    private JadwalPO selectedJadwal;
    private int selectedPaymentIndex = 0;
    private String selectedCategory = "Semua";
    private String searchQuery = "";
    private boolean showClosedSchedules = false;

    private Button tabKatalogBtn;
    private Button tabRiwayatBtn;
    private Label walletAmountLabel;
    private Components.NotificationBar notificationBar;
    private StackPane bodyHolder;

    private Label tokoMetaLabel;
    private FlowPane jadwalStrip;
    private GridPane menuGrid;
    private VBox cartItemsBox;
    private VBox paymentBox;
    private Label cartCountLabel;
    private Label cartBatchLabel;
    private Label cartTotalLabel;
    private Button checkoutBtn;
    private Button clearCartBtn;
    private boolean ignoreTokoChange = false;

    public KatalogFrame(
            Stage stage,
            Pelanggan pelanggan,
            AuthService authService,
            TokoRepository tokoRepo,
            PesananService pesananService) {
        this.stage = stage;
        this.pelanggan = pelanggan;
        this.authService = authService;
        this.tokoRepo = tokoRepo;
        this.pesananService = pesananService;

        List<Toko> tokoList = pesananService.daftarToko();
        if (!tokoList.isEmpty()) {
            this.selectedToko = tokoList.get(0);
            pickDefaultJadwal();
        }
    }

    public Scene createScene() {
        return createScene(1220, 760);
    }

    public Scene createScene(double width, double height) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-bg");

        root.setTop(buildTopBar());

        notificationBar = new Components.NotificationBar();
        bodyHolder = new StackPane();
        VBox.setVgrow(bodyHolder, Priority.ALWAYS);

        VBox centerStack = new VBox(12, notificationBar, bodyHolder);
        centerStack.setPadding(new Insets(16, 24, 16, 24));
        root.setCenter(centerStack);

        renderActiveTab();

        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(UiStyle.getStylesheetDataUri());
        return scene;
    }

    /** Package-private helper for automated visual audit. */
    void selectTab(String tab) {
        this.activeTab = tab;
        if (tabKatalogBtn != null && bodyHolder != null) {
            updateTabButtons();
            renderActiveTab();
        }
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(12);
        bar.getStyleClass().add("topbar");
        bar.setPadding(new Insets(0, 24, 0, 24));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setMinHeight(56);

        HBox brand = new HBox(10);
        brand.setAlignment(Pos.CENTER_LEFT);
        Label appName = new Label("The Order");
        appName.getStyleClass().add("title-md");
        brand.getChildren().addAll(Icons.brandMark(), appName);

        tabKatalogBtn = Components.attachTactilePress(new Button("Katalog"));
        tabRiwayatBtn = Components.attachTactilePress(new Button());
        updateTabButtons();

        tabKatalogBtn.setOnAction(e -> {
            activeTab = "katalog";
            updateTabButtons();
            renderActiveTab();
        });
        tabRiwayatBtn.setOnAction(e -> {
            activeTab = "riwayat";
            updateTabButtons();
            renderActiveTab();
        });

        HBox navTabs = new HBox(4, tabKatalogBtn, tabRiwayatBtn);
        navTabs.setAlignment(Pos.CENTER_LEFT);
        HBox.setMargin(navTabs, new Insets(0, 0, 0, 20));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Compact personal E-Wallet readout + Top Up
        HBox walletPill = new HBox(6);
        walletPill.getStyleClass().add("well");
        walletPill.setPadding(new Insets(6, 10, 6, 10));
        walletPill.setMaxHeight(Region.USE_PREF_SIZE);
        walletPill.setAlignment(Pos.CENTER_LEFT);
        walletAmountLabel = new Label();
        walletAmountLabel.getStyleClass().add("code-tag");
        walletPill.getChildren().addAll(Icons.wallet(Icons.ACCENT), walletAmountLabel);
        updateWalletDisplay();

        Button topUpBtn = Components.button("Top Up", Icons.plus(Icons.BODY), "btn-outline");
        topUpBtn.setOnAction(e -> handleTopUp());

        Separator vSep = new Separator(Orientation.VERTICAL);
        vSep.setMaxHeight(22);

        Label userLabel = new Label(pelanggan.getNama());
        userLabel.getStyleClass().add("title-sm");

        Button logoutBtn = Components.button("Keluar", Icons.logout(Icons.MUTED), "btn-ghost");
        logoutBtn.setOnAction(e -> {
            LoginFrame loginFrame = new LoginFrame(stage, authService, tokoRepo, pesananService);
            stage.setScene(loginFrame.createScene());
        });

        bar.getChildren().addAll(brand, navTabs, spacer, walletPill, topUpBtn, vSep, userLabel, logoutBtn);
        return bar;
    }

    private void updateWalletDisplay() {
        if (walletAmountLabel != null) {
            PembayaranEWallet ew = UiStyle.getWallet(pelanggan);
            walletAmountLabel.setText(UiStyle.formatRupiah(ew.getSaldo()));
        }
    }

    private void handleTopUp() {
        TextInputDialog dialog = new TextInputDialog("100000");
        dialog.setTitle("Top Up E-Wallet");
        dialog.setHeaderText("Tambah saldo E-Wallet — " + pelanggan.getNama());
        dialog.setContentText("Nominal top-up (Rp):");
        Optional<String> input = dialog.showAndWait();
        if (input.isEmpty()) {
            return;
        }
        try {
            double nominal = Double.parseDouble(input.get().trim());
            PembayaranEWallet updated = UiStyle.topUpWallet(pelanggan, nominal);
            updateWalletDisplay();
            if ("katalog".equals(activeTab)) {
                refreshCartPanel();
            }
            notificationBar.showSuccess(
                "Top-up berhasil. Saldo E-Wallet Anda sekarang " + UiStyle.formatRupiah(updated.getSaldo()) + "."
            );
        } catch (NumberFormatException ex) {
            notificationBar.showError("Nominal top-up harus berupa angka yang valid.");
        } catch (Exception ex) {
            notificationBar.showError(ex.getMessage());
        }
    }

    private List<Pembayaran> getCustomerPaymentMethods() {
        List<Pembayaran> result = new ArrayList<>();
        for (Pembayaran p : pesananService.getMetodePembayaran()) {
            if (p instanceof PembayaranEWallet) {
                result.add(UiStyle.getWallet(pelanggan));
            } else {
                result.add(p);
            }
        }
        return result;
    }

    private void updateTabButtons() {
        int riwayatCount = pesananService.riwayat(pelanggan).size();
        tabRiwayatBtn.setText("Riwayat Pesanan (" + riwayatCount + ")");
        if ("katalog".equals(activeTab)) {
            tabKatalogBtn.getStyleClass().setAll("tab-btn-active");
            tabRiwayatBtn.getStyleClass().setAll("tab-btn");
        } else {
            tabKatalogBtn.getStyleClass().setAll("tab-btn");
            tabRiwayatBtn.getStyleClass().setAll("tab-btn-active");
        }
    }

    private void renderActiveTab() {
        updateWalletDisplay();
        if ("katalog".equals(activeTab)) {
            bodyHolder.getChildren().setAll(buildKatalogWorkspace());
        } else {
            bodyHolder.getChildren().setAll(buildRiwayatView());
        }
    }

    private VBox buildKatalogWorkspace() {
        VBox wrapper = new VBox(16);

        // Unified Page-Level Context Strip (Store + Active Batch PO in 1 clean bar)
        wrapper.getChildren().add(buildUnifiedContextBar());

        // Split: Fluid Catalog Grid (Left) + Sticky Order Ledger (Right)
        HBox split = new HBox(20);
        split.setFillHeight(true);
        VBox.setVgrow(split, Priority.ALWAYS);

        VBox catalogColumn = buildCatalogColumn();
        ScrollPane leftScroll = new ScrollPane(catalogColumn);
        leftScroll.setFitToWidth(true);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        HBox.setHgrow(leftScroll, Priority.ALWAYS);

        VBox ledgerPanel = buildCartLedgerPanel();
        ledgerPanel.setPrefWidth(352);
        ledgerPanel.setMinWidth(320);
        ledgerPanel.setMaxWidth(372);

        split.getChildren().addAll(leftScroll, ledgerPanel);
        wrapper.getChildren().add(split);

        refreshTokoMeta();
        refreshJadwalStrip();
        refreshMenuGrid();
        refreshCartPanel();

        return wrapper;
    }

    private HBox buildUnifiedContextBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("context-bar");
        bar.setPadding(new Insets(12, 16, 12, 16));
        bar.setAlignment(Pos.CENTER_LEFT);

        // Left: Store Selector
        VBox storeCol = new VBox(5);
        storeCol.setMinWidth(240);
        storeCol.setPrefWidth(290);
        storeCol.setMaxWidth(320);

        HBox storeHead = new HBox(6, Icons.store(Icons.MUTED), label("Toko Pre-Order", "field-label"));
        storeHead.setAlignment(Pos.CENTER_LEFT);

        List<Toko> tokoList = pesananService.daftarToko();
        ComboBox<Toko> tokoCombo = new ComboBox<>();
        tokoCombo.getItems().addAll(tokoList);
        tokoCombo.setMaxWidth(Double.MAX_VALUE);

        tokoCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Toko item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNamaToko() + " — " + item.getAlamatToko());
            }
        });
        tokoCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Toko item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Belum ada toko" : item.getNamaToko());
            }
        });

        if (selectedToko != null && tokoList.contains(selectedToko)) {
            tokoCombo.setValue(selectedToko);
        } else if (!tokoList.isEmpty()) {
            selectedToko = tokoList.get(0);
            tokoCombo.setValue(selectedToko);
        }

        tokoCombo.valueProperty().addListener((obs, oldToko, newToko) -> {
            if (ignoreTokoChange || newToko == null || newToko == selectedToko) {
                return;
            }
            if (!pelanggan.getKeranjang().isKosong()) {
                boolean ok = UiStyle.showConfirm(
                    "Ganti Toko?",
                    "Keranjang masih berisi item dari toko sebelumnya. Mengganti toko akan mengosongkan keranjang. Lanjutkan?"
                );
                if (!ok) {
                    ignoreTokoChange = true;
                    tokoCombo.setValue(oldToko);
                    ignoreTokoChange = false;
                    return;
                }
                pelanggan.getKeranjang().kosongkan();
            }
            selectedToko = newToko;
            pickDefaultJadwal();
            refreshTokoMeta();
            refreshJadwalStrip();
            refreshMenuGrid();
            refreshCartPanel();
            notificationBar.showInfo("Menampilkan katalog " + selectedToko.getNamaToko() + ".");
        });

        tokoMetaLabel = new Label();
        tokoMetaLabel.getStyleClass().add("muted");
        tokoMetaLabel.setWrapText(true);

        storeCol.getChildren().addAll(storeHead, tokoCombo, tokoMetaLabel);

        Separator divider = new Separator(Orientation.VERTICAL);

        // Right: Active Batch PO Selector Strip
        VBox batchCol = new VBox(6);
        HBox.setHgrow(batchCol, Priority.ALWAYS);

        HBox batchHead = new HBox(8);
        batchHead.setAlignment(Pos.CENTER_LEFT);
        HBox batchTitle = new HBox(6, Icons.calendar(Icons.MUTED), label("Jadwal Batch PO", "field-label"));
        batchTitle.setAlignment(Pos.CENTER_LEFT);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        CheckBox showClosedCb = new CheckBox("Tampilkan jadwal tutup");
        showClosedCb.setSelected(showClosedSchedules);
        showClosedCb.setStyle("-fx-font-size: 12px; -fx-text-fill: #78716C;");
        showClosedCb.setOnAction(e -> {
            showClosedSchedules = showClosedCb.isSelected();
            refreshJadwalStrip();
        });
        batchHead.getChildren().addAll(batchTitle, sp, showClosedCb);

        jadwalStrip = new FlowPane(8, 8);
        batchCol.getChildren().addAll(batchHead, jadwalStrip);

        bar.getChildren().addAll(storeCol, divider, batchCol);
        return bar;
    }

    private VBox buildCatalogColumn() {
        VBox col = new VBox(14);
        col.setPadding(new Insets(0, 6, 12, 0));

        // Unified Filter & Search Row
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        HBox chips = new HBox(6);
        String[] categories = {"Semua", "Makanan", "Minuman", "Kue"};
        List<Button> chipBtns = new ArrayList<>();
        for (String cat : categories) {
            Button btn = Components.attachTactilePress(new Button(cat));
            btn.getStyleClass().setAll(cat.equals(selectedCategory) ? "filter-chip-active" : "filter-chip");
            btn.setOnAction(e -> {
                selectedCategory = cat;
                for (Button b : chipBtns) {
                    b.getStyleClass().setAll(b.getText().equals(selectedCategory) ? "filter-chip-active" : "filter-chip");
                }
                refreshMenuGrid();
            });
            chipBtns.add(btn);
            chips.getChildren().add(btn);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        StackPane searchWrap = new StackPane();
        searchWrap.setPrefWidth(210);
        TextField searchField = new TextField(searchQuery);
        searchField.setPromptText("Cari menu atau kode...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n.trim();
            refreshMenuGrid();
        });
        javafx.scene.Node searchIcon = Icons.search(Icons.MUTED);
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 10));
        searchWrap.getChildren().addAll(searchField, searchIcon);

        toolbar.getChildren().addAll(chips, sp, searchWrap);

        menuGrid = new GridPane();
        menuGrid.setHgap(16);
        menuGrid.setVgap(16);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setFillWidth(true);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setFillWidth(true);
        menuGrid.getColumnConstraints().addAll(c1, c2);

        col.getChildren().addAll(toolbar, menuGrid);
        return col;
    }

    private VBox buildCartLedgerPanel() {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("surface");
        panel.setPadding(new Insets(16));

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        HBox titleLine = new HBox(7, Icons.bag(Icons.ACCENT), label("Keranjang PO", "title-md"));
        titleLine.setAlignment(Pos.CENTER_LEFT);
        cartBatchLabel = new Label("Batch: -");
        cartBatchLabel.getStyleClass().add("muted");
        titleBox.getChildren().addAll(titleLine, cartBatchLabel);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        clearCartBtn = Components.button("Kosongkan", null, "btn-ghost");
        clearCartBtn.setOnAction(e -> {
            pelanggan.getKeranjang().kosongkan();
            refreshCartPanel();
        });
        header.getChildren().addAll(titleBox, sp, clearCartBtn);

        cartItemsBox = new VBox(0);
        ScrollPane itemsScroll = new ScrollPane(cartItemsBox);
        itemsScroll.setFitToWidth(true);
        itemsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(itemsScroll, Priority.ALWAYS);

        Label payTitle = label("Metode pembayaran", "field-label");
        paymentBox = new VBox(6);

        VBox totals = new VBox(6);
        totals.setPadding(new Insets(8, 0, 4, 0));

        HBox countRow = new HBox();
        Label cLbl = label("Jumlah item", "muted");
        Region sp1 = new Region();
        HBox.setHgrow(sp1, Priority.ALWAYS);
        cartCountLabel = new Label("0 item");
        cartCountLabel.getStyleClass().add("code-tag");
        countRow.getChildren().addAll(cLbl, sp1, cartCountLabel);

        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label tLbl = label("Total bayar", "title-sm");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        cartTotalLabel = new Label("Rp 0");
        cartTotalLabel.getStyleClass().add("price-accent");
        totalRow.getChildren().addAll(tLbl, sp2, cartTotalLabel);

        totals.getChildren().addAll(countRow, totalRow);

        checkoutBtn = Components.button("Checkout Pre-Order", Icons.arrowRight(Icons.WHITE), "btn-primary");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setOnAction(e -> handleCheckout());

        panel.getChildren().addAll(
            header,
            new Separator(),
            itemsScroll,
            new Separator(),
            new VBox(6, payTitle, paymentBox),
            new Separator(),
            totals,
            checkoutBtn
        );
        return panel;
    }

    private void pickDefaultJadwal() {
        selectedJadwal = null;
        if (selectedToko == null) {
            return;
        }
        List<JadwalPO> aktif = selectedToko.getJadwalAktif(LocalDate.now());
        if (!aktif.isEmpty()) {
            selectedJadwal = aktif.get(0);
        }
    }

    private void refreshTokoMeta() {
        if (selectedToko == null) {
            tokoMetaLabel.setText("Belum ada toko terdaftar.");
            return;
        }
        tokoMetaLabel.setText(selectedToko.getAlamatToko() + " · " + selectedToko.getPenjual().getNama());
    }

    private void refreshJadwalStrip() {
        jadwalStrip.getChildren().clear();
        if (selectedToko == null) {
            jadwalStrip.getChildren().add(label("Pilih toko terlebih dahulu.", "muted"));
            return;
        }

        LocalDate today = LocalDate.now();
        List<JadwalPO> list = showClosedSchedules
            ? selectedToko.getDaftarJadwal()
            : selectedToko.getJadwalAktif(today);

        if (list.isEmpty()) {
            jadwalStrip.getChildren().add(label("Belum ada jadwal PO yang buka hari ini.", "muted"));
            return;
        }

        if (selectedJadwal == null || !list.contains(selectedJadwal)) {
            selectedJadwal = list.get(0);
        }

        for (JadwalPO jadwal : list) {
            boolean isOpen = jadwal.isBuka(today);
            boolean isFull = jadwal.sisaKuota() <= 0;
            boolean isSelected = jadwal == selectedJadwal;

            VBox chip = new VBox(5);
            chip.getStyleClass().setAll(isSelected ? "surface-selected" : "surface-chip");
            chip.setPadding(new Insets(8, 12, 8, 12));
            chip.setMinWidth(210);
            chip.setStyle("-fx-cursor: hand;");

            HBox top = new HBox(7);
            top.setAlignment(Pos.CENTER_LEFT);
            String dotColor = (!isOpen || isFull) ? Icons.CRIMSON : Icons.FOREST;
            Label idLbl = new Label(jadwal.getIdJadwal());
            idLbl.getStyleClass().add("code-tag");
            Label pickupLbl = new Label("Ambil " + UiStyle.formatShortDate(jadwal.getTanggalAmbil()));
            pickupLbl.getStyleClass().add("title-sm");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label stateLbl = new Label(!isOpen ? "Tutup" : (isFull ? "Penuh" : "Sisa " + jadwal.sisaKuota()));
            stateLbl.getStyleClass().add("mono");
            stateLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + dotColor + ";");
            top.getChildren().addAll(Components.statusDot(dotColor), idLbl, pickupLbl, sp, stateLbl);

            double progress = jadwal.getKuota() > 0
                ? Math.min(1.0, (double) jadwal.getKuotaTerpakai() / jadwal.getKuota())
                : 1.0;
            ProgressBar bar = new ProgressBar(progress);
            bar.setMaxWidth(Double.MAX_VALUE);
            if (!isOpen || isFull) {
                bar.getStyleClass().add("progress-bar-full");
            } else if (progress >= 0.75) {
                bar.getStyleClass().add("progress-bar-warn");
            }

            HBox sub = new HBox(8);
            Label range = new Label(UiStyle.formatShortDate(jadwal.getTanggalBuka()) + " – " + UiStyle.formatShortDate(jadwal.getTanggalTutup()));
            range.getStyleClass().add("muted");
            Region sp2 = new Region();
            HBox.setHgrow(sp2, Priority.ALWAYS);
            Label ratio = new Label(jadwal.getKuotaTerpakai() + "/" + jadwal.getKuota());
            ratio.getStyleClass().add("code-tag");
            sub.getChildren().addAll(range, sp2, ratio);

            chip.getChildren().addAll(top, bar, sub);
            chip.setOnMouseClicked(e -> {
                selectedJadwal = jadwal;
                refreshJadwalStrip();
                refreshCartPanel();
            });
            jadwalStrip.getChildren().add(chip);
        }
    }

    private void refreshMenuGrid() {
        menuGrid.getChildren().clear();
        if (selectedToko == null) {
            return;
        }

        List<Menu> menus = selectedToko.getDaftarMenu();
        int shown = 0;
        for (Menu menu : menus) {
            if (!"Semua".equals(selectedCategory) && !menu.getKategori().equalsIgnoreCase(selectedCategory)) {
                continue;
            }
            if (!searchQuery.isEmpty()
                    && !menu.getNama().toLowerCase().contains(searchQuery.toLowerCase())
                    && !menu.getIdMenu().toLowerCase().contains(searchQuery.toLowerCase())) {
                continue;
            }
            VBox card = buildMenuCard(menu);
            card.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(card, Priority.ALWAYS);
            GridPane.setFillWidth(card, true);
            menuGrid.add(card, shown % 2, shown / 2);
            shown++;
        }

        if (shown == 0) {
            VBox empty = Components.emptyState(
                Icons.search(Icons.MUTED),
                "Menu tidak ditemukan",
                "Ubah kata kunci pencarian atau pilih kategori lain."
            );
            empty.setMaxWidth(Double.MAX_VALUE);
            menuGrid.add(empty, 0, 0, 2, 1);
        }
    }

    private record VariantOption(String display, String valueName, String code, double priceDelta, boolean isBase) {
        @Override
        public String toString() {
            return display;
        }
    }

    private List<VariantOption> buildMakananVariants(Makanan m) {
        String base = m.getPorsi().trim();
        Map<String, VariantOption> map = new LinkedHashMap<>();
        if (!base.equalsIgnoreCase("Hemat")) {
            map.put("HEMAT", new VariantOption("Hemat (-Rp 3.000)", "Hemat", "H", -3000, false));
        }
        map.put("BASE", new VariantOption(base + " (Standar)", base, "STD", 0, true));
        if (!base.equalsIgnoreCase("Jumbo")) {
            map.put("JUMBO", new VariantOption("Jumbo (+Rp 5.000)", "Jumbo", "J", 5000, false));
        }
        return new ArrayList<>(map.values());
    }

    private List<VariantOption> buildMinumanVariants(Minuman d) {
        String base = d.getSize().trim();
        Map<String, VariantOption> map = new LinkedHashMap<>();
        if (!base.equalsIgnoreCase("Small")) {
            map.put("SMALL", new VariantOption("Small (-Rp 2.000)", "Small", "S", -2000, false));
        }
        map.put("BASE", new VariantOption(base + " (Standar)", base, "STD", 0, true));
        if (!base.equalsIgnoreCase("Large")) {
            map.put("LARGE", new VariantOption("Large (+Rp 3.000)", "Large", "L", 3000, false));
        }
        return new ArrayList<>(map.values());
    }

    private VBox buildMenuCard(Menu menu) {
        VBox card = new VBox(10);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(16));
        card.setMinWidth(230);

        // Quiet metadata header: category dot + monospaced code + category
        HBox metaRow = new HBox(7);
        metaRow.setAlignment(Pos.CENTER_LEFT);
        Label codeMeta = new Label(menu.getIdMenu() + " · " + menu.getKategori());
        codeMeta.getStyleClass().add("code-tag");
        metaRow.getChildren().addAll(Components.statusDot(UiStyle.categoryDotColor(menu.getKategori())), codeMeta);

        Label nameLbl = new Label(menu.getNama());
        nameLbl.getStyleClass().add("title-md");
        nameLbl.setWrapText(true);

        Label priceLbl = new Label(UiStyle.formatRupiah(menu.getHarga()));
        priceLbl.getStyleClass().add("price");

        VBox infoBlock = new VBox(4, priceLbl);
        ComboBox<VariantOption> variantCombo = null;
        VBox variantField = null;

        if (menu instanceof Makanan m) {
            Label discNote = new Label("Diskon 10% otomatis untuk pembelian ≥ 10 pcs");
            discNote.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #166534;");
            discNote.setWrapText(true);
            infoBlock.getChildren().add(discNote);

            List<VariantOption> opts = buildMakananVariants(m);
            variantCombo = new ComboBox<>();
            variantCombo.getItems().addAll(opts);
            VariantOption def = opts.stream().filter(VariantOption::isBase).findFirst().orElse(opts.get(0));
            variantCombo.setValue(def);
            variantCombo.setMaxWidth(Double.MAX_VALUE);

            ComboBox<VariantOption> ref = variantCombo;
            ref.setOnAction(e -> {
                VariantOption sel = ref.getValue();
                if (sel != null) {
                    priceLbl.setText(UiStyle.formatRupiah(Math.max(1000, m.getHarga() + sel.priceDelta())));
                }
            });
            variantField = Components.labeledField("Porsi", variantCombo);
        } else if (menu instanceof Minuman d) {
            List<VariantOption> opts = buildMinumanVariants(d);
            variantCombo = new ComboBox<>();
            variantCombo.getItems().addAll(opts);
            VariantOption def = opts.stream().filter(VariantOption::isBase).findFirst().orElse(opts.get(0));
            variantCombo.setValue(def);
            variantCombo.setMaxWidth(Double.MAX_VALUE);

            ComboBox<VariantOption> ref = variantCombo;
            ref.setOnAction(e -> {
                VariantOption sel = ref.getValue();
                if (sel != null) {
                    priceLbl.setText(UiStyle.formatRupiah(Math.max(1000, d.getHarga() + sel.priceDelta())));
                }
            });
            variantField = Components.labeledField("Ukuran", variantCombo);
        } else if (menu instanceof Kue k) {
            Label spec = new Label(
                "Ukuran " + k.getUkuran() + " · Topping +" + UiStyle.formatRupiah(k.getBiayaTopping())
                + " (" + UiStyle.formatRupiah(k.getHarga() + k.getBiayaTopping()) + "/pcs)"
            );
            spec.getStyleClass().add("muted");
            spec.setWrapText(true);
            infoBlock.getChildren().add(spec);
        }

        Region vSpacer = new Region();
        VBox.setVgrow(vSpacer, Priority.ALWAYS);

        HBox actionRow = new HBox(8);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        Spinner<Integer> qtySpinner = new Spinner<>(1, 99, 1);
        qtySpinner.setEditable(true);
        qtySpinner.setPrefWidth(74);

        final ComboBox<VariantOption> chosenCombo = variantCombo;
        Button addBtn = Components.button("Tambah", Icons.plus(Icons.ACCENT_DARK), "btn-secondary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        addBtn.setOnAction(e -> {
            try {
                int qty = qtySpinner.getValue();
                String addedName = menu.getNama();
                if (chosenCombo != null && chosenCombo.getValue() != null && !chosenCombo.getValue().isBase()) {
                    VariantOption opt = chosenCombo.getValue();
                    double adjPrice = Math.max(1000, menu.getHarga() + opt.priceDelta());
                    String variantId = menu.getIdMenu() + "-" + opt.code();
                    addedName = menu.getNama() + " (" + opt.valueName() + ")";
                    Menu variantMenu = (menu instanceof Makanan)
                        ? new Makanan(variantId, addedName, adjPrice, opt.valueName())
                        : new Minuman(variantId, addedName, adjPrice, opt.valueName());
                    pelanggan.getKeranjang().tambahItem(variantMenu, qty);
                } else {
                    pesananService.tambahKeKeranjang(pelanggan, selectedToko, menu.getIdMenu(), qty);
                }
                refreshCartPanel();
                notificationBar.showSuccess(qty + "x " + addedName + " ditambahkan ke keranjang.");
            } catch (Exception ex) {
                notificationBar.showError("Gagal menambah item: " + ex.getMessage());
            }
        });

        actionRow.getChildren().addAll(qtySpinner, addBtn);

        card.getChildren().addAll(metaRow, nameLbl, infoBlock);
        if (variantField != null) {
            card.getChildren().add(variantField);
        }
        card.getChildren().addAll(vSpacer, actionRow);
        return card;
    }

    private void refreshCartPanel() {
        Keranjang keranjang = pelanggan.getKeranjang();
        List<ItemPesanan> items = keranjang.getDaftarItem();

        if (selectedJadwal != null) {
            cartBatchLabel.setText(selectedJadwal.getIdJadwal() + " · Ambil " + UiStyle.formatDate(selectedJadwal.getTanggalAmbil()));
        } else {
            cartBatchLabel.setText("Belum ada batch dipilih");
        }

        clearCartBtn.setVisible(!items.isEmpty());
        clearCartBtn.setManaged(!items.isEmpty());

        cartItemsBox.getChildren().clear();
        if (items.isEmpty()) {
            VBox empty = new VBox(6);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(28, 12, 28, 12));
            Label l1 = label("Keranjang kosong", "title-sm");
            Label l2 = label("Pilih menu di sebelah kiri untuk mulai Pre-Order.", "muted");
            l2.setWrapText(true);
            l2.setAlignment(Pos.CENTER);
            empty.getChildren().addAll(Icons.bag(Icons.MUTED), l1, l2);
            cartItemsBox.getChildren().add(empty);
        } else {
            for (int i = 0; i < items.size(); i++) {
                cartItemsBox.getChildren().add(buildCartItemRow(items.get(i)));
                if (i < items.size() - 1) {
                    cartItemsBox.getChildren().add(new Separator());
                }
            }
        }

        paymentBox.getChildren().clear();
        List<Pembayaran> methods = getCustomerPaymentMethods();
        if (selectedPaymentIndex >= methods.size()) {
            selectedPaymentIndex = 0;
        }
        ToggleGroup payGroup = new ToggleGroup();
        for (int i = 0; i < methods.size(); i++) {
            Pembayaran p = methods.get(i);
            String text = p.getNama();
            if (p instanceof PembayaranEWallet ew) {
                text += " · " + UiStyle.formatRupiah(ew.getSaldo());
            }
            RadioButton rb = new RadioButton(text);
            rb.setToggleGroup(payGroup);
            rb.setWrapText(true);
            rb.setStyle("-fx-font-size: 12px; -fx-text-fill: #1C1917;");
            final int idx = i;
            if (idx == selectedPaymentIndex) {
                rb.setSelected(true);
            }
            rb.setOnAction(e -> selectedPaymentIndex = idx);
            paymentBox.getChildren().add(rb);
        }

        int totalQty = items.stream().mapToInt(ItemPesanan::getJumlah).sum();
        cartCountLabel.setText(totalQty + " item");
        cartTotalLabel.setText(UiStyle.formatRupiah(keranjang.hitungTotal()));
        checkoutBtn.setDisable(items.isEmpty());
        updateWalletDisplay();
    }

    private VBox buildCartItemRow(ItemPesanan item) {
        Menu menu = item.getMenu();
        VBox row = new VBox(6);
        row.setPadding(new Insets(10, 2, 10, 2));

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(menu.getNama());
        name.getStyleClass().add("title-sm");
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);

        Button delBtn = Components.iconButton(Icons.trash(Icons.MUTED), "Hapus item", "btn-ghost");
        delBtn.setMinSize(26, 26);
        delBtn.setPadding(new Insets(4));
        delBtn.setOnAction(e -> {
            pelanggan.getKeranjang().hapusItem(menu.getIdMenu());
            refreshCartPanel();
        });
        top.getChildren().addAll(name, delBtn);

        HBox bottom = new HBox(6);
        bottom.setAlignment(Pos.CENTER_LEFT);

        Button minusBtn = Components.iconButton(Icons.minus(Icons.BODY), "Kurangi jumlah", "btn-outline");
        minusBtn.setMinSize(26, 26);
        minusBtn.setPadding(new Insets(4));
        minusBtn.setOnAction(e -> {
            if (item.getJumlah() <= 1) {
                pelanggan.getKeranjang().hapusItem(menu.getIdMenu());
            } else {
                item.setJumlah(item.getJumlah() - 1);
            }
            refreshCartPanel();
        });

        Label qtyLbl = new Label(String.valueOf(item.getJumlah()));
        qtyLbl.getStyleClass().add("code-tag");
        qtyLbl.setMinWidth(26);
        qtyLbl.setAlignment(Pos.CENTER);

        Button plusBtn = Components.iconButton(Icons.plus(Icons.BODY), "Tambah jumlah", "btn-outline");
        plusBtn.setMinSize(26, 26);
        plusBtn.setPadding(new Insets(4));
        plusBtn.setOnAction(e -> {
            item.setJumlah(item.getJumlah() + 1);
            refreshCartPanel();
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label subtotalLbl = new Label(UiStyle.formatRupiah(item.hitungSubtotal()));
        subtotalLbl.getStyleClass().addAll("mono", "title-sm");

        bottom.getChildren().addAll(minusBtn, qtyLbl, plusBtn, sp, subtotalLbl);
        row.getChildren().addAll(top, bottom);

        if (menu instanceof Makanan m) {
            if (item.getJumlah() >= 10) {
                double hemat = (menu.getHarga() * item.getJumlah()) - item.hitungSubtotal();
                Label discLbl = new Label("Diskon 10% aktif · Hemat " + UiStyle.formatRupiah(hemat));
                discLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #166534;");
                row.getChildren().add(discLbl);
            } else {
                Label hint = new Label("Porsi " + m.getPorsi() + " · +" + (10 - item.getJumlah()) + " lagi untuk diskon 10%");
                hint.getStyleClass().add("muted");
                row.getChildren().add(hint);
            }
        } else if (menu instanceof Minuman d) {
            row.getChildren().add(label("Ukuran " + d.getSize(), "muted"));
        } else if (menu instanceof Kue k) {
            row.getChildren().add(label("Ukuran " + k.getUkuran() + " · termasuk topping", "muted"));
        }

        return row;
    }

    private void handleCheckout() {
        if (selectedToko == null) {
            UiStyle.showError("Checkout Ditolak", "Pilih toko terlebih dahulu.");
            return;
        }
        if (selectedJadwal == null) {
            UiStyle.showError("Checkout Ditolak", "Belum ada jadwal PO yang dipilih atau dibuka.");
            return;
        }
        List<Pembayaran> methods = getCustomerPaymentMethods();
        if (methods.isEmpty() || selectedPaymentIndex < 0 || selectedPaymentIndex >= methods.size()) {
            UiStyle.showError("Checkout Ditolak", "Pilih metode pembayaran terlebih dahulu.");
            return;
        }
        Pembayaran paymentToUse = methods.get(selectedPaymentIndex);

        try {
            Pesanan pesanan = pesananService.checkout(pelanggan, selectedToko, selectedJadwal, paymentToUse);
            updateWalletDisplay();
            activeTab = "riwayat";
            updateTabButtons();
            renderActiveTab();
            notificationBar.showSuccess("Pesanan " + pesanan.getIdPesanan() + " berhasil dibuat.");
            UiStyle.showReceiptDialog(pesanan, paymentToUse.getNama());
        } catch (KuotaPenuhException ex) {
            UiStyle.showError("Kuota PO Penuh", ex.getMessage());
        } catch (SaldoTidakCukupException ex) {
            UiStyle.showError(
                "Saldo E-Wallet Tidak Cukup",
                ex.getMessage() + "\nGunakan tombol 'Top Up' di bar atas untuk menambah saldo Anda."
            );
        } catch (IllegalStateException ex) {
            UiStyle.showError("Checkout Ditolak", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            UiStyle.showError("Data Tidak Valid", ex.getMessage());
        } catch (Exception ex) {
            UiStyle.showError("Terjadi Kesalahan", ex.getMessage());
        }
    }

    private ScrollPane buildRiwayatView() {
        VBox centered = new VBox(16);
        centered.setMaxWidth(920);
        centered.setPadding(new Insets(0, 4, 24, 4));

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titles = new VBox(2,
            label("Riwayat Pesanan", "title-lg"),
            label("Progres pesanan Pre-Order Anda diperbarui langsung oleh penjual.", "muted")
        );
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button refreshBtn = Components.button("Segarkan", Icons.refresh(Icons.BODY), "btn-outline");
        refreshBtn.setOnAction(e -> {
            updateTabButtons();
            renderActiveTab();
        });
        header.getChildren().addAll(titles, sp, refreshBtn);
        centered.getChildren().add(header);

        List<Pesanan> list = new ArrayList<>(pesananService.riwayat(pelanggan));
        Collections.reverse(list);

        if (list.isEmpty()) {
            centered.getChildren().add(Components.emptyState(
                Icons.receipt(Icons.MUTED),
                "Belum ada riwayat pesanan",
                "Tambahkan menu dari Katalog dan lakukan checkout untuk melihat progres pesanan di sini."
            ));
        } else {
            for (Pesanan pesanan : list) {
                centered.getChildren().add(buildOrderHistoryCard(pesanan));
            }
        }

        StackPane alignWrap = new StackPane(centered);
        alignWrap.setAlignment(Pos.TOP_CENTER);

        ScrollPane scroll = new ScrollPane(alignWrap);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }

    private VBox buildOrderHistoryCard(Pesanan pesanan) {
        VBox card = new VBox(14);
        card.getStyleClass().add("surface");
        card.setPadding(new Insets(18, 20, 18, 20));

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Label idLbl = new Label(pesanan.getIdPesanan());
        idLbl.getStyleClass().addAll("mono", "title-md");
        Label meta = new Label(
            pesanan.getToko().getNamaToko()
            + " · Batch " + pesanan.getJadwal().getIdJadwal()
            + " · Ambil " + UiStyle.formatDate(pesanan.getJadwal().getTanggalAmbil())
        );
        meta.getStyleClass().add("muted");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        header.getChildren().addAll(idLbl, meta, sp, UiStyle.createStatusBadge(pesanan.getStatus()));

        VBox stepper = buildStatusStepper(pesanan.getStatus());

        VBox items = new VBox(6);
        for (ItemPesanan item : pesanan.getDaftarItem()) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            Label qty = new Label(item.getJumlah() + "x");
            qty.getStyleClass().add("code-tag");
            qty.setMinWidth(32);
            Label name = new Label(item.getMenu().getNama());
            name.getStyleClass().add("body-text");
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);
            Label sub = new Label(UiStyle.formatRupiah(item.hitungSubtotal()));
            sub.getStyleClass().addAll("mono", "title-sm");
            row.getChildren().addAll(qty, name, sub);
            items.getChildren().add(row);
        }

        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_LEFT);
        Button receiptBtn = Components.button("Lihat Struk", Icons.receipt(Icons.BODY), "btn-outline");
        receiptBtn.setOnAction(e -> UiStyle.showReceiptDialog(pesanan, "-"));
        Region fSp = new Region();
        HBox.setHgrow(fSp, Priority.ALWAYS);
        Label totalLbl = label("Total", "muted");
        Label totalVal = new Label(UiStyle.formatRupiah(pesanan.hitungTotal()));
        totalVal.getStyleClass().add("price-accent");
        footer.getChildren().addAll(receiptBtn, fSp, totalLbl, totalVal);

        card.getChildren().addAll(header, stepper, new Separator(), items, new Separator(), footer);
        return card;
    }

    private VBox buildStatusStepper(StatusPesanan currentStatus) {
        VBox box = new VBox(6);
        if (currentStatus == StatusPesanan.DIBATALKAN) {
            Label cancelled = UiStyle.createBadge("Pesanan ini telah dibatalkan oleh penjual.", "badge-crimson");
            box.getChildren().add(cancelled);
            return box;
        }

        StatusPesanan[] steps = {
            StatusPesanan.MENUNGGU_PEMBAYARAN,
            StatusPesanan.DIBAYAR,
            StatusPesanan.DIPROSES,
            StatusPesanan.SIAP_DIAMBIL,
            StatusPesanan.SELESAI
        };
        int activeIdx = 0;
        for (int i = 0; i < steps.length; i++) {
            if (steps[i] == currentStatus) {
                activeIdx = i;
                break;
            }
        }

        HBox row = new HBox(8);
        for (int i = 0; i < steps.length; i++) {
            boolean reached = i <= activeIdx;
            VBox stepCol = new VBox(4);
            HBox.setHgrow(stepCol, Priority.ALWAYS);

            Region bar = new Region();
            bar.setPrefHeight(5);
            bar.setStyle(
                "-fx-background-color: " + (reached ? "#E8451C" : "#E5E3DC") + ";"
                + "-fx-background-radius: 999;"
            );

            Label lbl = new Label(UiStyle.statusLabel(steps[i]));
            lbl.setStyle(
                "-fx-font-size: 11px;"
                + (reached ? "-fx-font-weight: bold; -fx-text-fill: #0B162C;" : "-fx-text-fill: #9CA3AF;")
            );

            stepCol.getChildren().addAll(bar, lbl);
            row.getChildren().add(stepCol);
        }
        box.getChildren().add(row);
        return box;
    }

    private Label label(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().add(styleClass);
        return l;
    }
}