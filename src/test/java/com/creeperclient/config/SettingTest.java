package com.creeperclient.config;

import com.google.gson.JsonPrimitive;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Logica pura de los ajustes (sin Minecraft): rangos, pasos, JSON y reinicio a valores por defecto. */
class SettingTest {
    private static Setting.Int scale() {
        return new Setting.Int("scale", "Scale", 100, 50, 300, 10, "%");
    }

    @Test
    void intIsClampedToItsRange() {
        Setting.Int s = scale();
        s.set(1000);
        assertEquals(300, (int) s.get());
        s.set(-5);
        assertEquals(50, (int) s.get());
    }

    @Test
    void intSnapsToItsStep() {
        Setting.Int s = scale();
        s.set(104);
        assertEquals(100, (int) s.get());
        s.set(106);
        assertEquals(110, (int) s.get());
    }

    @Test
    void intFractionAndSetFraction() {
        Setting.Int s = scale();
        s.setFraction(1f);
        assertEquals(300, (int) s.get());
        assertEquals(1f, s.fraction(), 0.0001f);
        s.setFraction(0f);
        assertEquals(50, (int) s.get());
        assertEquals(0f, s.fraction(), 0.0001f);
        s.setFraction(2f); // fuera de rango: se limita
        assertEquals(300, (int) s.get());
    }

    @Test
    void intJsonRoundTripAndBadInput() {
        Setting.Int s = scale();
        s.set(200);
        assertEquals(200, s.toJson().getAsInt());
        s.fromJson(new JsonPrimitive(9999));
        assertEquals(300, (int) s.get());
        s.fromJson(new JsonPrimitive("no es un numero"));
        assertEquals(300, (int) s.get()); // entrada invalida: se conserva el valor
    }

    @Test
    void resetRestoresDefault() {
        Setting.Int s = scale();
        s.set(200);
        s.reset();
        assertEquals(100, (int) s.get());
    }

    @Test
    void boolToggleAndJson() {
        Setting.Bool b = new Setting.Bool("b", "B", false);
        b.toggle();
        assertTrue(b.get());
        b.fromJson(new JsonPrimitive("true")); // una cadena no es booleano: se ignora
        assertTrue(b.get());
        b.fromJson(new JsonPrimitive(false));
        assertFalse(b.get());
    }

    @Test
    void choiceWrapsAround() {
        Setting.Choice c = new Setting.Choice("c", "C", 0, "A", "B", "C");
        c.cycle();
        assertEquals("B", c.name());
        c.set(4);
        assertEquals("B", c.name());
        c.set(-1);
        assertEquals("C", c.name());
    }

    @Test
    void colorAlwaysOpaque() {
        Setting.Color c = new Setting.Color("c", "C", 0xFFFFFFFF);
        c.fromJson(new JsonPrimitive(0x00112233));
        assertEquals(0xFF112233, (int) c.get());
    }
}
