package az.miyav.desktop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WindowFrameTest {
    @Test
    void windowFitsCommonScreensWithoutMaximizing() {
        assertFits(1280, 720);
        assertFits(1366, 768);
        assertFits(1920, 1080);
        assertFits(1024, 640);
    }

    @Test
    void windowFitsScaledLogicalResolutions() {
        assertFits(1366 / 1.25, 768 / 1.25);
        assertFits(1366 / 1.5, 768 / 1.5);
        assertFits(1920 / 1.25, 1080 / 1.25);
        assertFits(1920 / 1.5, 1080 / 1.5);
        assertFits(1280 / 1.5, 720 / 1.5);
    }

    @Test
    void largeScreenUsesTheTargetSizeAndStaysCentered() {
        WindowFrame.Box box = WindowFrame.within(0, 0, 1920, 1080);
        assertEquals(WindowFrame.TARGET_WIDTH, box.width(), 0.5);
        assertEquals(WindowFrame.TARGET_HEIGHT, box.height(), 0.5);
        assertEquals((1920 - box.width()) / 2, box.x(), 0.5);
        assertEquals((1080 - box.height()) / 2, box.y(), 0.5);
        assertTrue(box.width() < 1920);
        assertTrue(box.height() < 1080);
    }

    private static void assertFits(double width, double height) {
        WindowFrame.Box box = WindowFrame.within(0, 0, width, height);
        assertTrue(box.inside(0, 0, width, height), box.toString());
        assertTrue(box.minWidth() <= width);
        assertTrue(box.minHeight() <= height);
    }
}
