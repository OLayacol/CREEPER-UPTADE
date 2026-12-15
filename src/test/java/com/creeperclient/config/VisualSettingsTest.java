package com.creeperclient.config;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualSettingsTest {
    @BeforeEach
    @AfterEach
    void reset() {
        VisualSettings.resetAll();
    }

    @Test
    void defaultsAreTheOriginalDesign() {
        assertEquals(100, (int) VisualSettings.green.get());
        assertEquals(100, (int) VisualSettings.creeperSize.get());
        assertTrue(VisualSettings.sideCreepers.get());
        assertTrue(VisualSettings.cornerHeads.get());
        assertTrue(VisualSettings.animations.get());
    }

    @Test
    void valuesAreClampedAndResettable() {
        VisualSettings.creeperSize.set(1000);
        assertEquals(150, (int) VisualSettings.creeperSize.get());
        VisualSettings.panelOpacity.set(0);
        assertEquals(40, (int) VisualSettings.panelOpacity.get());
        VisualSettings.sideCreepers.set(false);
        VisualSettings.resetAll();
        assertTrue(VisualSettings.sideCreepers.get());
        assertEquals(90, (int) VisualSettings.panelOpacity.get());
    }

    @Test
    void jsonRoundTripKeepsEverything() {
        VisualSettings.creeperSize.set(70);
        VisualSettings.cornerHeads.set(false);
        VisualSettings.borderGlow.set(20);
        JsonObject saved = VisualSettings.toJson();
        VisualSettings.resetAll();
        VisualSettings.fromJson(saved);
        assertEquals(70, (int) VisualSettings.creeperSize.get());
        assertFalse(VisualSettings.cornerHeads.get());
        assertEquals(20, (int) VisualSettings.borderGlow.get());
    }

    @Test
    void fromJsonIgnoresGarbage() {
        VisualSettings.fromJson(null);
        VisualSettings.fromJson(new com.google.gson.JsonPrimitive("basura"));
        assertEquals(100, (int) VisualSettings.green.get());
    }

    @Test
    void tintScalesChannelsAndKeepsAlpha() {
        assertEquals(0xFF35D235, VisualSettings.tint(0xFF35D235, 100));
        assertEquals(0xFF404040, VisualSettings.tint(0xFF808080, 50));
        assertEquals(0xFFFFFFFF, VisualSettings.tint(0xFFC8C8C8, 140));
        assertEquals(0x80102030, VisualSettings.tint(0x80102030, 100));
    }
}
