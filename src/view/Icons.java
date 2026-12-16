package view;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Single-weight vector SVG icon library (24x24 viewBox, 1.8px stroke, optical centering).
 * Replaces raw emojis and boxy text placeholders across TheOrder.
 */
public final class Icons {

    public static final String INK = "#0B162C";
    public static final String BODY = "#3B4454";
    public static final String MUTED = "#6B7280";
    public static final String ACCENT = "#E8451C";
    public static final String ACCENT_DARK = "#C73612";
    public static final String FOREST = "#15803D";
    public static final String COBALT = "#1D4ED8";
    public static final String CRIMSON = "#B91C1C";
    public static final String WHITE = "#FFFFFF";

    private Icons() {
    }

    /** Geometric kitchen cloche brand mark aligned with TheOrder vermilion identity. */
    public static Node brandMark() {
        StackPane tile = new StackPane();
        tile.setMinSize(30, 30);
        tile.setPrefSize(30, 30);
        tile.setMaxSize(30, 30);
        tile.setStyle("-fx-background-color: #E8451C; -fx-background-radius: 7;");
        tile.getChildren().add(strokeIcon(
            "M3 18h18 M5 18a7 7 0 0 1 14 0 M12 11V8 M10 8h4",
            WHITE,
            17
        ));
        return tile;
    }

    public static Node orders(String color) {
        return strokeIcon(
            "M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2 M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v0a2 2 0 0 1-2 2h-2a2 2 0 0 1-2-2z M9 12h6 M9 16h4",
            color,
            16
        );
    }

    public static Node menu(String color) {
        return strokeIcon(
            "M4 6h16 M4 12h16 M4 18h10 M18 16v4 M16 18h4",
            color,
            16
        );
    }

    public static Node calendar(String color) {
        return strokeIcon(
            "M5 4h14a2 2 0 0 1 2 2v13a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z M16 2v4 M8 2v4 M3 10h18",
            color,
            16
        );
    }

    public static Node store(String color) {
        return strokeIcon(
            "M3 9l1.5-5h15L21 9 M3 9a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0 M5 12v8h14v-8 M10 20v-5h4v5",
            color,
            16
        );
    }

    public static Node bag(String color) {
        return strokeIcon(
            "M6 7h12l1 13H5L6 7z M9 7V6a3 3 0 0 1 6 0v1",
            color,
            16
        );
    }

    public static Node wallet(String color) {
        return strokeIcon(
            "M3 7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7z M16 12h5 M17 12a1 1 0 1 0 0.01 0",
            color,
            15
        );
    }

    public static Node plus(String color) {
        return strokeIcon("M12 5v14 M5 12h14", color, 14);
    }

    public static Node minus(String color) {
        return strokeIcon("M5 12h14", color, 13);
    }

    public static Node edit(String color) {
        return strokeIcon(
            "M12 20h9 M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z",
            color,
            14
        );
    }

    public static Node trash(String color) {
        return strokeIcon(
            "M3 6h18 M8 6V4h8v2 M6 6l1 14h10l1-14 M10 11v5 M14 11v5",
            color,
            14
        );
    }

    public static Node search(String color) {
        return strokeIcon("M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16z M21 21l-4.35-4.35", color, 14);
    }

    public static Node logout(String color) {
        return strokeIcon("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5 M21 12H9", color, 15);
    }

    public static Node receipt(String color) {
        return strokeIcon(
            "M6 3h12v18l-3-2-3 2-3-2-3 2V3z M9 8h6 M9 12h6 M9 16h4",
            color,
            15
        );
    }

    public static Node refresh(String color) {
        return strokeIcon(
            "M20 11a8 8 0 1 0 2 5.3 M20 4v7h-7",
            color,
            14
        );
    }

    public static Node check(String color) {
        return strokeIcon("M5 13l4 4L19 7", color, 15);
    }

    public static Node arrowRight(String color) {
        return strokeIcon("M5 12h14 M13 6l6 6-6 6", color, 14);
    }

    public static Node info(String color) {
        return strokeIcon("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z M12 16v-4 M12 8h.01", color, 15);
    }

    public static Node alert(String color) {
        return strokeIcon("M12 3L2 20h20L12 3z M12 10v4 M12 17h.01", color, 15);
    }

    public static Node close(String color) {
        return strokeIcon("M6 6l12 12 M18 6L6 18", color, 13);
    }

    private static Node strokeIcon(String svgData, String hexColor, double size) {
        Rectangle viewBox = new Rectangle(0, 0, 24, 24);
        viewBox.setFill(Color.TRANSPARENT);

        SVGPath path = new SVGPath();
        path.setContent(svgData);
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(hexColor));
        path.setStrokeWidth(1.85);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Group group = new Group(viewBox, path);
        double scale = size / 24.0;
        group.setScaleX(scale);
        group.setScaleY(scale);

        StackPane holder = new StackPane(group);
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        holder.setAlignment(Pos.CENTER);
        holder.setMouseTransparent(true);
        return holder;
    }
}
