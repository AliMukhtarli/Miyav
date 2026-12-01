package az.miyav.desktop.user;

import az.miyav.desktop.admin.Components;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Equal profile tiles: a short label, a large figure, and an optional caption. */
final class ProfileStatTiles {
    private ProfileStatTiles() {
    }

    static HBox row(VBox... tiles) {
        HBox row = new HBox(10, tiles);
        row.setFillHeight(true);
        return row;
    }

    static VBox tile(String label, Label value, Label caption) {
        Label title = Components.label(label, "stat-label");
        title.setTextOverrun(OverrunStyle.ELLIPSIS);
        title.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(6, title, value);
        if (caption == null) {
            caption = Components.label(" ", "stat-label");
        }
        caption.getStyleClass().add("stat-caption");
        caption.setMinHeight(16);
        box.getChildren().add(caption);
        box.getStyleClass().add("stat-tile");
        box.setFillWidth(true);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMaxHeight(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }
}
