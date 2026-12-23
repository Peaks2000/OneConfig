package org.polyfrost.oneconfig.api.hud.v1;

import kotlin.Unit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HudClickInputTest {
    private static final int LEFT = HudMouseButton.Left.ordinal();
    private static final long LONG_FRAME_MILLIS = 300L;

    static class ClickHud extends TextHud {
        ClickHud() { super("click-hud", "Click Hud", Hud.Category.getINFO(), "", ""); }
        @Override public String getText() { return "hi"; }
    }

    private final ClickHud hud = new ClickHud();
    private int clicks;

    @BeforeEach
    void showHud() {
        ConfigManager.active();
        HudManager.INSTANCE.getActiveInstances().add(hud);
        hud.isVisible().setValue(true);
    }

    @AfterEach
    void removeHud() {
        HudClickRegions.removeClickRegion(hud, "button");
        HudManager.INSTANCE.getActiveInstances().remove(hud);
    }

    private void declareRegion() {
        HudClickRegions.clickRegion(hud, "button", 0f, 0f, 20f, 20f, false, HudMouseButton.Left,
                HudClickRegions.defaultRegionExpiryMillis(hud), () -> {
                    clicks++;
                    return Unit.INSTANCE;
                });
    }

    private void drawHud() {
        HudClickInput.INSTANCE.markDrawn();
        declareRegion();
    }

    private void movePointerOntoRegion() {
        HudClickInput.INSTANCE.updatePointer(hud.getFrameX() + 5f, hud.getFrameY() + 5f, true);
    }

    private void beginFrame() {
        movePointerOntoRegion();
        HudClickInput.INSTANCE.beginFrame();
    }

    @Test
    void clickDuringLongFrameRegisters() throws InterruptedException {
        beginFrame();
        drawHud();
        Thread.sleep(LONG_FRAME_MILLIS);
        movePointerOntoRegion();

        assertTrue(HudClickInput.INSTANCE.consumeButton(LEFT, true));
        assertTrue(HudClickInput.INSTANCE.consumeButton(LEFT, false));
        assertEquals(1, clicks);
    }

    @Test
    void regionExpiresOnceItsHudStopsDeclaringIt() throws InterruptedException {
        beginFrame();
        drawHud();
        Thread.sleep(LONG_FRAME_MILLIS);
        beginFrame();
        HudClickInput.INSTANCE.markDrawn();
        movePointerOntoRegion();

        assertFalse(HudClickInput.INSTANCE.consumeButton(LEFT, true));
    }

    @Test
    void clickPassesThroughHudThatIsNoLongerDrawn() {
        beginFrame();
        drawHud();
        beginFrame();
        movePointerOntoRegion();

        assertFalse(HudClickInput.INSTANCE.consumeButton(LEFT, true));
    }
}
