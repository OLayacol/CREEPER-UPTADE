package com.creeperclient.rendering;

import org.junit.jupiter.api.Test;

import static com.creeperclient.rendering.HeadAnimation.BOOM_MS;
import static com.creeperclient.rendering.HeadAnimation.FIRST_MS;
import static com.creeperclient.rendering.HeadAnimation.FUSE_MS;
import static com.creeperclient.rendering.HeadAnimation.PERIOD_MS;
import static com.creeperclient.rendering.HeadAnimation.RESPAWN_MS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeadAnimationTest {
    @Test
    void idleBeforeTheFirstFuse() {
        assertSame(HeadAnimation.IDLE, HeadAnimation.at(0, 0));
        assertSame(HeadAnimation.IDLE, HeadAnimation.at(FIRST_MS - 1, 0));
    }

    @Test
    void fuseSwellsAndBlinks() {
        HeadAnimation.State s = HeadAnimation.at(FIRST_MS + 100, 0);
        assertTrue(s.visible());
        assertTrue(s.size() > 1f);
        assertTrue(s.flash() > 0f);
        assertEquals(-1f, s.boom(), 0.0001f);
    }

    @Test
    void explosionHidesTheHead() {
        HeadAnimation.State s = HeadAnimation.at(FIRST_MS + FUSE_MS + 100, 0);
        assertFalse(s.visible());
        assertEquals(100f / BOOM_MS, s.boom(), 0.0001f);
    }

    @Test
    void headRespawnsThenIdles() {
        HeadAnimation.State mid = HeadAnimation.at(FIRST_MS + FUSE_MS + BOOM_MS + RESPAWN_MS / 2, 0);
        assertTrue(mid.visible());
        assertEquals(0.5f, mid.size(), 0.0001f);
        assertSame(HeadAnimation.IDLE, HeadAnimation.at(FIRST_MS + FUSE_MS + BOOM_MS + RESPAWN_MS + 10, 0));
    }

    @Test
    void cycleRepeatsEveryPeriod() {
        assertFalse(HeadAnimation.at(FIRST_MS + PERIOD_MS + FUSE_MS + 10, 0).visible());
    }

    @Test
    void cornersAreStaggered() {
        assertSame(HeadAnimation.IDLE, HeadAnimation.at(FIRST_MS + FUSE_MS + 10, 1));
        assertFalse(HeadAnimation.at(FIRST_MS + PERIOD_MS / 4 + FUSE_MS + 10, 1).visible());
    }
}
