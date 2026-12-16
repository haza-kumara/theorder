package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Reusable Anti-Slop UI primitives enforcing tactile micro-feedback,
 * optical icon alignment, WCAG tooltips, and non-blocking inline feedback.
 */
public final class Components {

    private Components() {
    }

    /** Tactile physical press micro-scaling (scale 0.97 on press, instant release). */
    public static <T extends ButtonBase> T attachTactilePress(T btn) {
        btn.setOnMousePressed(e -> {
            if (!btn.isDisabled()) {
                btn.setScaleX(0.97);
                btn.setScaleY(0.97);
            }
        });
        btn.setOnMouseReleased(e -> {
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        btn.setOnMouseExited(e -> {
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }

    public static Button button(String text, Node icon, String styleClass) {
        Button btn = new Button(text);
        if (icon != null) {
            btn.setGraphic(icon);
            btn.setGraphicTextGap(7);
        }
        btn.getStyleClass().setAll(styleClass);
        return attachTactilePress(btn);
    }

    public static Button iconButton(Node icon, String tooltipText, String styleClass) {
        Button btn = new Button();
        btn.setGraphic(icon);
        btn.getStyleClass().setAll(styleClass);
        btn.setPadding(new Insets(6));
        btn.setMinSize(30, 30);
        if (tooltipText != null && !tooltipText.isBlank()) {
            btn.setTooltip(new Tooltip(tooltipText));
            btn.setAccessibleText(tooltipText);
        }
        return attachTactilePress(btn);
    }

    public static Circle statusDot(String hexColor) {
        Circle dot = new Circle(4);
        dot.setFill(Color.web(hexColor));
        return dot;
    }

    public static VBox labeledField(String labelText, Node field) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        return new VBox(5, lbl, field);
    }

    public static VBox emptyState(Node icon, String title, String subtitle) {
        VBox box = new VBox(8);
        box.getStyleClass().add("surface");
        box.setPadding(new Insets(36, 24, 36, 24));
        box.setAlignment(Pos.CENTER);

        StackPane iconWrap = new StackPane(icon);
        iconWrap.setMinSize(40, 40);
        iconWrap.setPrefSize(40, 40);
        iconWrap.setMaxSize(40, 40);
        iconWrap.setStyle("-fx-background-color: #EFECE6; -fx-background-radius: 10;");

        Label t = new Label(title);
        t.getStyleClass().add("title-md");

        Label s = new Label(subtitle);
        s.getStyleClass().add("muted");
        s.setWrapText(true);
        s.setMaxWidth(420);
        s.setAlignment(Pos.CENTER);

        box.getChildren().addAll(iconWrap, t, s);
        return box;
    }

    /**
     * Non-blocking inline feedback bar replacing modal Alert spam for routine actions.
     */
    public static final class NotificationBar extends HBox {

        private final StackPane iconSlot = new StackPane();
        private final Label messageLabel = new Label();

        public NotificationBar() {
            super(10);
            setAlignment(Pos.CENTER_LEFT);
            setPadding(new Insets(10, 14, 10, 14));
            setVisible(false);
            setManaged(false);

            messageLabel.setWrapText(true);
            HBox.setHgrow(messageLabel, Priority.ALWAYS);

            Button dismissBtn = iconButton(Icons.close(Icons.MUTED), "Tutup notifikasi", "btn-ghost");
            dismissBtn.setMinSize(24, 24);
            dismissBtn.setPadding(new Insets(3));
            dismissBtn.setOnAction(e -> hide());

            getChildren().addAll(iconSlot, messageLabel, dismissBtn);
        }

        public void showSuccess(String msg) {
            show(msg, "notice-success", Icons.check(Icons.FOREST));
        }

        public void showError(String msg) {
            show(msg, "notice-error", Icons.alert(Icons.CRIMSON));
        }

        public void showInfo(String msg) {
            show(msg, "notice-info", Icons.info(Icons.ACCENT));
        }

        private void show(String msg, String styleClass, Node icon) {
            getStyleClass().setAll("notice-bar", styleClass);
            iconSlot.getChildren().setAll(icon);
            messageLabel.setText(msg);
            setVisible(true);
            setManaged(true);
        }

        public void hide() {
            setVisible(false);
            setManaged(false);
        }
    }
}
