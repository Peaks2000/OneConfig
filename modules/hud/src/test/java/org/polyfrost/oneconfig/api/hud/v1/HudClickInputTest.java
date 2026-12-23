package org.polyfrost.oneconfig.api.hud.v1;

import kotlin.Unit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;

import static org.junit.jupiter.api.Assertions.assertFalse;

class HudClickInputTest {
    private static final int LEFT = HudMouseButton.Left.ordinal();

    static class ClickHud extends TextHud {
        ClickHud() { super("click-hud", "Click Hud", Hud.Category.getINFO(), "", ""); }
        @Override public String getText() { return "hi"; }
    }

    private final ClickHud hud = new ClickHud();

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
                HudClickRegions.defaultRegionExpiryMillis(hud), () -> Unit.INSTANCE);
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
    void clickPassesThroughHudThatIsNoLongerDrawn() {
        beginFrame();
        drawHud();
        beginFrame();
        movePointerOntoRegion();

        assertFalse(HudClickInput.INSTANCE.consumeButton(LEFT, true));
    }
}
