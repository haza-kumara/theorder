package view;

import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.ItemPesanan;
import model.Makanan;
import model.Pelanggan;
import model.Pesanan;
import model.StatusPesanan;
import model.Toko;
import payment.PembayaranEWallet;

/**
 * Design system tokens & shared helpers for TheOrder ("Warm Tactile Kitchen
 * Ledger").
 * Strictly enforces 2 font families (Segoe UI + Consolas), 8-pt spacing,
 * concentric radii,
 * hairline containment, and 8-state interactive feedback with WCAG focus rings.
 */
public final class UiStyle {

    private static final AtomicInteger ID_COUNTER = new AtomicInteger(10);
    private static final Map<String, PembayaranEWallet> WALLET_BY_PELANGGAN = new HashMap<>();

    private static final String[] BULAN_ID = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private static final String CSS = """
            .root {
                -fx-font-family: "Segoe UI", sans-serif;
                -fx-font-size: 13px;
                -fx-background-color: #F7F6F3;
                -fx-text-fill: #0B162C;
            }
            .app-bg {
                -fx-background-color: #F7F6F3;
            }
            .topbar {
                -fx-background-color: #FFFFFF;
                -fx-border-color: transparent transparent #E5E3DC transparent;
                -fx-border-width: 0 0 1 0;
            }
            .sidebar {
                -fx-background-color: #FFFFFF;
                -fx-border-color: transparent #E5E3DC transparent transparent;
                -fx-border-width: 0 1 0 0;
            }
            .hero-panel {
                -fx-background-color: #FFFFFF;
                -fx-border-color: transparent #E5E3DC transparent transparent;
                -fx-border-width: 0 1 0 0;
            }
            .surface {
                -fx-background-color: #FFFFFF;
                -fx-background-radius: 12;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 12;
                -fx-border-width: 1;
            }
            .surface-selected {
                -fx-background-color: #FFF3EF;
                -fx-background-radius: 10;
                -fx-border-color: #E8451C;
                -fx-border-radius: 10;
                -fx-border-width: 1.5;
            }
            .surface-chip {
                -fx-background-color: #FAF9F7;
                -fx-background-radius: 10;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 10;
                -fx-border-width: 1;
            }
            .surface-chip:hover {
                -fx-border-color: #CFCBC2;
                -fx-background-color: #FFFFFF;
            }
            .well {
                -fx-background-color: #F7F6F3;
                -fx-background-radius: 8;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 8;
                -fx-border-width: 1;
            }
            .context-bar {
                -fx-background-color: #FFFFFF;
                -fx-background-radius: 12;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 12;
                -fx-border-width: 1;
            }
            .telemetry-strip {
                -fx-background-color: #FFFFFF;
                -fx-background-radius: 12;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 12;
                -fx-border-width: 1;
            }

            /* Typography: 2 Families Only (Segoe UI + Consolas) */
            .title-xl {
                -fx-font-size: 22px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }
            .title-lg {
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }
            .title-md {
                -fx-font-size: 15px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }
            .title-sm {
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }
            .body-text {
                -fx-font-size: 13px;
                -fx-text-fill: #3B4454;
            }
            .muted {
                -fx-font-size: 12px;
                -fx-text-fill: #6B7280;
            }
            .field-label {
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-text-fill: #3B4454;
            }
            .mono {
                -fx-font-family: "Consolas", monospace;
            }
            .code-tag {
                -fx-font-family: "Consolas", monospace;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-text-fill: #4B5563;
            }
            .price {
                -fx-font-family: "Consolas", monospace;
                -fx-font-size: 15px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }
            .price-accent {
                -fx-font-family: "Consolas", monospace;
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-text-fill: #E8451C;
            }
            .metric-val {
                -fx-font-family: "Consolas", monospace;
                -fx-font-size: 20px;
                -fx-font-weight: bold;
                -fx-text-fill: #0B162C;
            }

            /* Inputs: Crisp Hairline + WCAG Focus Ring */
            .text-field, .password-field, .text-area {
                -fx-background-color: #FFFFFF;
                -fx-border-color: #D5D2CA;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 8 10 8 10;
                -fx-text-fill: #0B162C;
                -fx-prompt-text-fill: #9CA3AF;
            }
            .text-field:hover, .password-field:hover, .text-area:hover {
                -fx-border-color: #9CA3AF;
            }
            .text-field:focused, .password-field:focused, .text-area:focused {
                -fx-border-color: #E8451C;
                -fx-border-width: 1.5;
                -fx-effect: dropshadow(gaussian, rgba(232, 69, 28, 0.18), 0, 1.0, 0, 0);
            }
            .text-field:disabled, .combo-box:disabled {
                -fx-background-color: #F7F6F3;
                -fx-opacity: 0.78;
            }
            .search-field {
                -fx-padding: 7 10 7 32;
            }
            .combo-box > .text-field, .date-picker > .text-field, .spinner > .text-field {
                -fx-border-color: transparent;
                -fx-background-color: transparent;
                -fx-effect: null;
                -fx-padding: 6 8 6 8;
            }
            .combo-box, .date-picker, .spinner {
                -fx-background-color: #FFFFFF;
                -fx-border-color: #D5D2CA;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            }
            .combo-box:hover, .date-picker:hover, .spinner:hover {
                -fx-border-color: #9CA3AF;
            }
            .combo-box:focused, .date-picker:focused, .spinner:focused {
                -fx-border-color: #E8451C;
                -fx-border-width: 1.5;
            }

            /* 8-State Interactive Buttons (Concentric 6px Radius) */
            .btn-primary {
                -fx-alignment: CENTER;
                -fx-background-color: #E8451C;
                -fx-text-fill: #FFFFFF;
                -fx-font-weight: bold;
                -fx-background-radius: 6;
                -fx-border-color: transparent;
                -fx-border-radius: 6;
                -fx-border-width: 1.5;
                -fx-padding: 8 16 8 16;
                -fx-cursor: hand;
            }
            .btn-primary:hover {
                -fx-background-color: #CC3814;
            }
            .btn-primary:pressed {
                -fx-background-color: #AD2D0E;
            }
            .btn-primary:focused {
                -fx-border-color: #0B162C;
            }
            .btn-primary:disabled {
                -fx-background-color: #9CA3AF;
                -fx-opacity: 0.55;
                -fx-cursor: default;
            }

            .btn-secondary {
                -fx-alignment: CENTER;
                -fx-background-color: #FFF3EF;
                -fx-text-fill: #C73612;
                -fx-font-weight: bold;
                -fx-border-color: #FCD2C5;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-border-width: 1;
                -fx-padding: 7 12 7 12;
                -fx-cursor: hand;
            }
            .btn-secondary:hover {
                -fx-background-color: #FFE4DC;
                -fx-border-color: #F8B4A0;
            }
            .btn-secondary:pressed {
                -fx-background-color: #FDD2C5;
            }
            .btn-secondary:focused {
                -fx-border-color: #E8451C;
                -fx-border-width: 1.5;
            }

            .btn-outline {
                -fx-alignment: CENTER;
                -fx-background-color: #FFFFFF;
                -fx-text-fill: #3B4454;
                -fx-font-weight: bold;
                -fx-border-color: #D5D2CA;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-border-width: 1;
                -fx-padding: 7 12 7 12;
                -fx-cursor: hand;
            }
            .btn-outline:hover {
                -fx-background-color: #F7F6F3;
                -fx-border-color: #9CA3AF;
            }
            .btn-outline:pressed {
                -fx-background-color: #EFECE6;
            }
            .btn-outline:focused {
                -fx-border-color: #E8451C;
                -fx-border-width: 1.5;
            }

            .btn-ghost {
                -fx-alignment: CENTER;
                -fx-background-color: transparent;
                -fx-text-fill: #4B5563;
                -fx-font-weight: bold;
                -fx-background-radius: 6;
                -fx-border-color: transparent;
                -fx-border-radius: 6;
                -fx-border-width: 1.5;
                -fx-padding: 6 10 6 10;
                -fx-cursor: hand;
            }
            .btn-ghost:hover {
                -fx-background-color: #F1F0EC;
                -fx-text-fill: #0B162C;
            }
            .btn-ghost:pressed {
                -fx-background-color: #E5E3DC;
            }
            .btn-ghost:focused {
                -fx-border-color: #E8451C;
            }

            .btn-danger {
                -fx-alignment: CENTER;
                -fx-background-color: #FEF2F2;
                -fx-text-fill: #B91C1C;
                -fx-font-weight: bold;
                -fx-border-color: #FECACA;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-border-width: 1;
                -fx-padding: 6 10 6 10;
                -fx-cursor: hand;
            }
            .btn-danger:hover {
                -fx-background-color: #FEE2E2;
                -fx-border-color: #F87171;
            }
            .btn-danger:pressed {
                -fx-background-color: #FECACA;
            }
            .btn-danger:focused {
                -fx-border-color: #B91C1C;
                -fx-border-width: 1.5;
            }

            /* Topbar Underline Navigation Tabs */
            .tab-btn {
                -fx-alignment: CENTER;
                -fx-background-color: transparent;
                -fx-text-fill: #6B7280;
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-border-color: transparent transparent transparent transparent;
                -fx-border-width: 0 0 2 0;
                -fx-padding: 16 12 14 12;
                -fx-cursor: hand;
            }
            .tab-btn:hover {
                -fx-text-fill: #0B162C;
            }
            .tab-btn:focused {
                -fx-text-fill: #E8451C;
            }
            .tab-btn-active {
                -fx-alignment: CENTER;
                -fx-background-color: transparent;
                -fx-text-fill: #0B162C;
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-border-color: transparent transparent #E8451C transparent;
                -fx-border-width: 0 0 2 0;
                -fx-padding: 16 12 14 12;
                -fx-cursor: hand;
            }

            /* Sidebar Navigation (Subtle Left Hairline Accent) */
            .nav-btn {
                -fx-background-color: transparent;
                -fx-text-fill: #4B5563;
                -fx-font-weight: bold;
                -fx-alignment: CENTER_LEFT;
                -fx-background-radius: 6;
                -fx-border-color: transparent transparent transparent transparent;
                -fx-border-width: 0 0 0 3;
                -fx-padding: 9 12 9 11;
                -fx-cursor: hand;
            }
            .nav-btn:hover {
                -fx-background-color: #F7F6F3;
                -fx-text-fill: #0B162C;
            }
            .nav-btn:focused {
                -fx-background-color: #F1F0EC;
            }
            .nav-btn-active {
                -fx-background-color: #FFF3EF;
                -fx-text-fill: #C73612;
                -fx-font-weight: bold;
                -fx-alignment: CENTER_LEFT;
                -fx-background-radius: 0 6 6 0;
                -fx-border-color: transparent transparent transparent #E8451C;
                -fx-border-width: 0 0 0 3;
                -fx-padding: 9 12 9 11;
                -fx-cursor: hand;
            }

            /* Segmented Control (Outer 8px, Pad 4px -> Inner 4px Concentric) */
            .segment-box {
                -fx-background-color: #F1F0EC;
                -fx-background-radius: 8;
                -fx-padding: 4;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 8;
                -fx-border-width: 1;
            }
            .segment-btn {
                -fx-alignment: CENTER;
                -fx-background-color: transparent;
                -fx-text-fill: #6B7280;
                -fx-font-weight: bold;
                -fx-background-radius: 4;
                -fx-padding: 7 12 7 12;
                -fx-cursor: hand;
            }
            .segment-btn:hover {
                -fx-text-fill: #0B162C;
            }
            .segment-btn-active {
                -fx-alignment: CENTER;
                -fx-background-color: #FFFFFF;
                -fx-text-fill: #0B162C;
                -fx-font-weight: bold;
                -fx-background-radius: 4;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 4;
                -fx-border-width: 1;
                -fx-padding: 6 12 6 12;
                -fx-cursor: hand;
            }

            /* Compact Filter Chips */
            .filter-chip {
                -fx-alignment: CENTER;
                -fx-background-color: transparent;
                -fx-text-fill: #4B5563;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-border-color: #E5E3DC;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 5 12 5 12;
                -fx-cursor: hand;
            }
            .filter-chip:hover {
                -fx-background-color: #FFFFFF;
                -fx-text-fill: #0B162C;
                -fx-border-color: #CFCBC2;
            }
            .filter-chip:focused {
                -fx-border-color: #E8451C;
            }
            .filter-chip-active {
                -fx-alignment: CENTER;
                -fx-background-color: #0B162C;
                -fx-text-fill: #FFFFFF;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-border-color: #0B162C;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
                -fx-padding: 5 12 5 12;
                -fx-cursor: hand;
            }

            /* Semantic Badges (Restrained, Functional Only) */
            .badge {
                -fx-font-size: 11px;
                -fx-font-weight: bold;
                -fx-background-radius: 6;
                -fx-border-radius: 6;
                -fx-border-width: 1;
                -fx-padding: 2 8 2 8;
            }
            .badge-forest {
                -fx-background-color: #ECFDF3;
                -fx-text-fill: #15803D;
                -fx-border-color: #BBF7D0;
            }
            .badge-cobalt {
                -fx-background-color: #EFF6FF;
                -fx-text-fill: #1D4ED8;
                -fx-border-color: #BFDBFE;
            }
            .badge-ochre {
                -fx-background-color: #FEFCE8;
                -fx-text-fill: #B45309;
                -fx-border-color: #FDE68A;
            }
            .badge-crimson {
                -fx-background-color: #FEF2F2;
                -fx-text-fill: #B91C1C;
                -fx-border-color: #FECACA;
            }
            .badge-stone {
                -fx-background-color: #F7F6F3;
                -fx-text-fill: #4B5563;
                -fx-border-color: #E5E3DC;
            }

            /* Inline Notification Bar */
            .notice-bar {
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-width: 1;
            }
            .notice-success {
                -fx-background-color: #ECFDF3;
                -fx-border-color: #BBF7D0;
            }
            .notice-success .label {
                -fx-text-fill: #15803D;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
            }
            .notice-error {
                -fx-background-color: #FEF2F2;
                -fx-border-color: #FECACA;
            }
            .notice-error .label {
                -fx-text-fill: #B91C1C;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
            }
            .notice-info {
                -fx-background-color: #FFF3EF;
                -fx-border-color: #FCD2C5;
            }
            .notice-info .label {
                -fx-text-fill: #C73612;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
            }

            /* ScrollPane & ProgressBar */
            .scroll-pane {
                -fx-background-color: transparent;
                -fx-border-color: transparent;
            }
            .scroll-pane > .viewport {
                -fx-background-color: transparent;
            }
            .progress-bar {
                -fx-pref-height: 6;
                -fx-min-height: 6;
                -fx-max-height: 6;
            }
            .progress-bar > .track {
                -fx-background-color: #E5E3DC;
                -fx-background-radius: 999;
            }
            .progress-bar > .bar {
                -fx-background-color: #15803D;
                -fx-background-radius: 999;
                -fx-background-insets: 0;
            }
            .progress-bar-warn > .bar {
                -fx-background-color: #E8451C;
            }
            .progress-bar-full > .bar {
                -fx-background-color: #B91C1C;
            }
            .separator > .line {
                -fx-border-color: #E5E3DC;
                -fx-border-width: 1 0 0 0;
            }
            .separator:vertical > .line {
                -fx-border-color: #E5E3DC;
                -fx-border-width: 0 0 0 1;
            }
            """;

    private static final String STYLESHEET_DATA_URI = "data:text/css;base64,"
            + Base64.getEncoder().encodeToString(CSS.getBytes(StandardCharsets.UTF_8));

    private UiStyle() {
    }

    public static String getStylesheetDataUri() {
        return STYLESHEET_DATA_URI;
    }

    public static String nextId(String prefix) {
        return prefix + String.format("%02d", ID_COUNTER.getAndIncrement());
    }

    public static String menuPrefix(String kategori) {
        if ("Makanan".equalsIgnoreCase(kategori)) {
            return "MK";
        }
        if ("Minuman".equalsIgnoreCase(kategori)) {
            return "MN";
        }
        if ("Kue".equalsIgnoreCase(kategori)) {
            return "KU";
        }
        return "M";
    }

    public static String nextMenuId(String kategori, Toko toko) {
        String prefix = menuPrefix(kategori);
        for (int i = 1; i <= 999; i++) {
            String candidate = prefix + String.format("%02d", i);
            if (toko == null || toko.cariMenu(candidate) == null) {
                return candidate;
            }
        }
        return nextId(prefix);
    }

    public static String nextJadwalId(Toko toko) {
        for (int i = 1; i <= 999; i++) {
            String candidate = "J" + String.format("%02d", i);
            if (toko == null || toko.cariJadwal(candidate) == null) {
                return candidate;
            }
        }
        return nextId("J");
    }

    // ==================== PER-CUSTOMER E-WALLET REGISTRY ====================
    public static void registerWallet(String pelangganId, double saldoAwal) {
        if (pelangganId == null || pelangganId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pelanggan tidak boleh kosong!");
        }
        if (saldoAwal < 0) {
            throw new IllegalArgumentException("Saldo awal E-Wallet tidak boleh negatif!");
        }
        WALLET_BY_PELANGGAN.put(pelangganId, new PembayaranEWallet(saldoAwal));
    }

    public static PembayaranEWallet getWallet(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh kosong!");
        }
        return WALLET_BY_PELANGGAN.computeIfAbsent(pelanggan.getId(), id -> {
            double defaultSaldo = "P01".equals(id) ? 500_000 : 250_000;
            return new PembayaranEWallet(defaultSaldo);
        });
    }

    public static PembayaranEWallet topUpWallet(Pelanggan pelanggan, double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Nominal top-up harus lebih dari 0!");
        }
        PembayaranEWallet current = getWallet(pelanggan);
        PembayaranEWallet updated = new PembayaranEWallet(current.getSaldo() + jumlah);
        WALLET_BY_PELANGGAN.put(pelanggan.getId(), updated);
        return updated;
    }

    // ==================== FORMATTING & STATUS ====================
    public static String formatRupiah(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return "Rp " + formatter.format(Math.round(amount));
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.getDayOfMonth() + " " + BULAN_ID[date.getMonthValue() - 1] + " " + date.getYear();
    }

    public static String formatShortDate(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.getDayOfMonth() + " " + BULAN_ID[date.getMonthValue() - 1];
    }

    public static String statusLabel(StatusPesanan status) {
        if (status == null) {
            return "-";
        }
        return switch (status) {
            case MENUNGGU_PEMBAYARAN -> "Menunggu Bayar";
            case DIBAYAR -> "Dibayar";
            case DIPROSES -> "Diproses";
            case SIAP_DIAMBIL -> "Siap Diambil";
            case SELESAI -> "Selesai";
            case DIBATALKAN -> "Dibatalkan";
        };
    }

    public static String categoryDotColor(String kategori) {
        if ("Makanan".equalsIgnoreCase(kategori)) {
            return Icons.ACCENT;
        }
        if ("Minuman".equalsIgnoreCase(kategori)) {
            return Icons.COBALT;
        }
        return "#A16207";
    }

    public static Label createBadge(String text, String colorClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("badge", colorClass);
        return label;
    }

    public static Label createStatusBadge(StatusPesanan status) {
        String colorClass = switch (status) {
            case MENUNGGU_PEMBAYARAN -> "badge-ochre";
            case DIBAYAR -> "badge-cobalt";
            case DIPROSES -> "badge-ochre";
            case SIAP_DIAMBIL -> "badge-forest";
            case SELESAI -> "badge-stone";
            case DIBATALKAN -> "badge-crimson";
        };
        return createBadge(statusLabel(status), colorClass);
    }

    // ==================== DIALOGS & RECEIPT ====================
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null || message.isBlank() ? "Terjadi kesalahan." : message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static void showReceiptDialog(Pesanan pesanan, String metodeBayar) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Struk Pesanan — " + pesanan.getIdPesanan());
        dialog.getDialogPane().getStylesheets().add(getStylesheetDataUri());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20));
        content.setPrefWidth(440);
        content.getStyleClass().add("surface");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        Label h = new Label("Struk Pre-Order");
        h.getStyleClass().add("title-lg");
        Label idLbl = new Label(pesanan.getIdPesanan() + " · " + pesanan.getToko().getNamaToko());
        idLbl.getStyleClass().add("code-tag");
        titleBox.getChildren().addAll(h, idLbl);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        header.getChildren().addAll(titleBox, sp, createStatusBadge(pesanan.getStatus()));

        VBox meta = new VBox(6);
        meta.getChildren().addAll(
                receiptMetaRow("Pelanggan",
                        pesanan.getPelanggan().getNama() + " (" + pesanan.getPelanggan().getNoHp() + ")"),
                receiptMetaRow("Alamat toko", pesanan.getToko().getAlamatToko()),
                receiptMetaRow("Batch & ambil",
                        pesanan.getJadwal().getIdJadwal() + " · " + formatDate(pesanan.getJadwal().getTanggalAmbil())));
        if (metodeBayar != null && !metodeBayar.isBlank() && !"-".equals(metodeBayar)) {
            meta.getChildren().add(receiptMetaRow("Pembayaran", metodeBayar));
        }

        VBox itemsBox = new VBox(8);
        double totalHemat = 0;
        for (ItemPesanan item : pesanan.getDaftarItem()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label qty = new Label(item.getJumlah() + "x");
            qty.getStyleClass().add("code-tag");
            qty.setMinWidth(32);
            Label left = new Label(item.getMenu().getNama());
            left.setWrapText(true);
            left.setMaxWidth(Double.MAX_VALUE);
            left.getStyleClass().add("body-text");
            HBox.setHgrow(left, Priority.ALWAYS);
            Label right = new Label(formatRupiah(item.hitungSubtotal()));
            right.getStyleClass().addAll("mono", "title-sm");
            row.getChildren().addAll(qty, left, right);
            itemsBox.getChildren().add(row);

            if (item.getMenu() instanceof Makanan && item.getJumlah() >= 10) {
                double raw = item.getMenu().getHarga() * item.getJumlah();
                totalHemat += (raw - item.hitungSubtotal());
            }
        }

        VBox footer = new VBox(6);
        if (totalHemat > 0) {
            HBox discRow = new HBox();
            Label d1 = new Label("Hemat diskon grosir (10%)");
            d1.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #166534;");
            Region dSp = new Region();
            HBox.setHgrow(dSp, Priority.ALWAYS);
            Label d2 = new Label("-" + formatRupiah(totalHemat));
            d2.getStyleClass().add("mono");
            d2.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #166534;");
            discRow.getChildren().addAll(d1, dSp, d2);
            footer.getChildren().add(discRow);
        }

        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label t1 = new Label("Total pembayaran");
        t1.getStyleClass().add("title-md");
        Region tSp = new Region();
        HBox.setHgrow(tSp, Priority.ALWAYS);
        Label t2 = new Label(formatRupiah(pesanan.hitungTotal()));
        t2.getStyleClass().add("price-accent");
        totalRow.getChildren().addAll(t1, tSp, t2);
        footer.getChildren().add(totalRow);

        content.getChildren().addAll(header, new Separator(), meta, new Separator(), itemsBox, new Separator(), footer);
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private static HBox receiptMetaRow(String key, String value) {
        HBox row = new HBox(10);
        Label k = new Label(key);
        k.getStyleClass().add("muted");
        k.setMinWidth(96);
        Label v = new Label(value);
        v.setWrapText(true);
        v.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1C1917;");
        row.getChildren().addAll(k, v);
        return row;
    }
}
