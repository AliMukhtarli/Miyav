package az.miyav.desktop;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Fits a window inside the usable screen. Sizes are in JavaFX pixels, which already follow Windows
 * display scaling, so 125% and 150% do not need a separate code path.
 */
public final class WindowFrame {
    static final double TARGET_WIDTH = 1280;
    static final double TARGET_HEIGHT = 800;
    static final double COMFORT_MIN_WIDTH = 960;
    static final double COMFORT_MIN_HEIGHT = 600;
    private static final double MARGIN = 16;

    private WindowFrame() {
    }

    record Box(double x, double y, double width, double height, double minWidth, double minHeight) {
        boolean inside(double screenX, double screenY, double screenWidth, double screenHeight) {
            return x >= screenX - 0.5
                    && y >= screenY - 0.5
                    && x + width <= screenX + screenWidth + 0.5
                    && y + height <= screenY + screenHeight + 0.5
                    && width <= screenWidth + 0.5
                    && height <= screenHeight + 0.5
                    && minWidth <= width + 0.5
                    && minHeight <= height + 0.5;
        }
    }

    /** Initial frame: large enough to use the screen, never larger than it, and not forced to maximized. */
    static Box within(double screenX, double screenY, double screenWidth, double screenHeight) {
        double availableWidth = Math.max(1, screenWidth - MARGIN);
        double availableHeight = Math.max(1, screenHeight - MARGIN);
        double minWidth = Math.min(COMFORT_MIN_WIDTH, availableWidth);
        double minHeight = Math.min(COMFORT_MIN_HEIGHT, availableHeight);
        double width = Math.max(Math.min(TARGET_WIDTH, availableWidth), minWidth);
        double height = Math.max(Math.min(TARGET_HEIGHT, availableHeight), minHeight);
        double x = screenX + Math.max(0, (screenWidth - width) / 2.0);
        double y = screenY + Math.max(0, (screenHeight - height) / 2.0);
        return new Box(x, y, width, height, minWidth, minHeight);
    }

    static void place(Stage stage) {
        Rectangle2D screen = visualBounds(stage);
        Box box = within(screen.getMinX(), screen.getMinY(), screen.getWidth(), screen.getHeight());
        stage.setMinWidth(box.minWidth());
        stage.setMinHeight(box.minHeight());
        stage.setWidth(box.width());
        stage.setHeight(box.height());
        stage.setX(box.x());
        stage.setY(box.y());
    }

    /** Pulls a window that is larger than the screen, or hanging off it, back into the visible area. */
    public static void keepInside(Window window) {
        Rectangle2D screen = visualBounds(window);
        double width = window.getWidth();
        double height = window.getHeight();
        if (Double.isNaN(width) || Double.isNaN(height) || width <= 0 || height <= 0) {
            return;
        }
        double fittedWidth = Math.min(width, Math.max(1, screen.getWidth() - MARGIN));
        double fittedHeight = Math.min(height, Math.max(1, screen.getHeight() - MARGIN));
        if (window instanceof Stage stage) {
            stage.setWidth(fittedWidth);
            stage.setHeight(fittedHeight);
            stage.setMinWidth(Math.min(stage.getMinWidth(), fittedWidth));
            stage.setMinHeight(Math.min(stage.getMinHeight(), fittedHeight));
        }
        double x = Double.isNaN(window.getX()) ? screen.getMinX() : window.getX();
        double y = Double.isNaN(window.getY()) ? screen.getMinY() : window.getY();
        window.setX(clamp(x, screen.getMinX(), screen.getMaxX() - fittedWidth));
        window.setY(clamp(y, screen.getMinY(), screen.getMaxY() - fittedHeight));
    }

    static Rectangle2D visualBounds(Window window) {
        double x = window == null || Double.isNaN(window.getX()) ? 0 : window.getX();
        double y = window == null || Double.isNaN(window.getY()) ? 0 : window.getY();
        double width = window == null || Double.isNaN(window.getWidth()) || window.getWidth() <= 0 ? 1 : window.getWidth();
        double height = window == null || Double.isNaN(window.getHeight()) || window.getHeight() <= 0 ? 1 : window.getHeight();
        var screens = Screen.getScreensForRectangle(x, y, width, height);
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        return screen.getVisualBounds();
    }

    private static double clamp(double value, double min, double max) {
        if (max < min) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
