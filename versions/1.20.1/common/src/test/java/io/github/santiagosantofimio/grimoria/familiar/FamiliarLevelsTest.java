package io.github.santiagosantofimio.grimoria.familiar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FamiliarLevelsTest {

    private final FamiliarLevels levels = FamiliarLevels.DEFAULT;

    @Test
    void levelsChangeAtTheirThresholds() {
        assertEquals(1, levels.levelFor(0));
        assertEquals(1, levels.levelFor(39));
        assertEquals(2, levels.levelFor(40));
        assertEquals(2, levels.levelFor(149));
        assertEquals(3, levels.levelFor(150));
        assertEquals(3, levels.levelFor(Integer.MAX_VALUE));
    }

    @Test
    void progressStartsOverOnEachLevel() {
        assertEquals(0.0, levels.progress(0), 1.0E-9);
        assertEquals(0.5, levels.progress(20), 1.0E-9);
        assertEquals(0.0, levels.progress(40), 1.0E-9);
        assertEquals(0.5, levels.progress(95), 1.0E-9);
        assertEquals(1.0, levels.progress(150), 1.0E-9);
    }

    @Test
    void equalThresholdsSkipTheMiddleLevel() {
        FamiliarLevels flat = new FamiliarLevels(10, 10);
        assertEquals(3, flat.levelFor(10));
        assertTrue(flat.progress(5) > 0.0);
    }

    @Test
    void secondsLeftRoundsUpAndNeverGoesNegative() {
        assertEquals(60, FamiliarLevels.secondsLeft(1200L, 0L));
        assertEquals(1, FamiliarLevels.secondsLeft(1200L, 1199L));
        assertEquals(0, FamiliarLevels.secondsLeft(1200L, 1200L));
        assertEquals(0, FamiliarLevels.secondsLeft(0L, 5000L));
    }
}
