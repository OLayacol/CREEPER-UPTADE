package com.creeperclient.hud;

import com.creeperclient.config.ConfigManager;
import com.creeperclient.config.Setting;
import com.creeperclient.modules.Module;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Modulo que se dibuja en pantalla. La posicion se guarda como fraccion del tamano de la interfaz
 * (0..1), asi se adapta a cualquier resolucion y escala de GUI. Tamano y colores son ajustes.
 */
public abstract class HudModule extends Module {
    protected static final int PAD = 3;

    public final Setting.Int scale = add(new Setting.Int("scale", "Scale", 100, 50, 300, 10, "%"));
    public final Setting.Int opacity = add(new Setting.Int("opacity", "Opacity", 100, 10, 100, 5, "%"));
    public final Setting.Color color = add(new Setting.Color("color", "Text color", 0xFFFFFFFF));
    public final Setting.Bool background = add(new Setting.Bool("background", "Background", true));
    public final Setting.Bool shadow = add(new Setting.Bool("shadow", "Text shadow", true));

    private final float defaultX;
    private final float defaultY;
    public float x;
    public float y;

    protected HudModule(String id, String name, String description, boolean isNew, boolean defaultEnabled, float defaultX, float defaultY) {
        super(id, name, description, Category.HUD, isNew, defaultEnabled);
        this.defaultX = defaultX;
        this.defaultY = defaultY;
        this.x = defaultX;
        this.y = defaultY;
    }

    protected HudModule(String id, String name, String description, Category category, boolean isNew, boolean defaultEnabled, float defaultX, float defaultY) {
        super(id, name, description, category, isNew, defaultEnabled);
        this.defaultX = defaultX;
        this.defaultY = defaultY;
        this.x = defaultX;
        this.y = defaultY;
    }

    /** Ancho del contenido (sin relleno ni escala). */
    protected abstract int contentWidth(Minecraft mc, boolean editing);

    protected abstract int contentHeight(Minecraft mc, boolean editing);

    protected abstract void drawContent(GuiGraphicsExtractor g, Minecraft mc, boolean editing);

    public final int boxWidth(Minecraft mc, boolean editing) {
        return contentWidth(mc, editing) + PAD * 2;
    }

    public final int boxHeight(Minecraft mc, boolean editing) {
        return contentHeight(mc, editing) + PAD * 2;
    }

    /** Aplica la opacidad del modulo al canal alfa de un color ARGB. */
    public final int tint(int argb) {
        int a = Math.round(((argb >>> 24) & 0xFF) * opacity.get() / 100f);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public final float factor() {
        return scale.get() / 100f;
    }

    /** Rectangulo en pixeles de GUI: {x, y, ancho, alto} ya escalado. */
    public final float[] bounds(Minecraft mc, boolean editing) {
        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();
        float f = factor();
        return new float[]{x * guiW, y * guiH, boxWidth(mc, editing) * f, boxHeight(mc, editing) * f};
    }

    public final void moveTo(Minecraft mc, float pixelX, float pixelY) {
        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();
        float[] b = bounds(mc, true);
        float maxX = Math.max(0f, guiW - b[2]);
        float maxY = Math.max(0f, guiH - b[3]);
        x = Math.max(0f, Math.min(maxX, pixelX)) / guiW;
        y = Math.max(0f, Math.min(maxY, pixelY)) / guiH;
        ConfigManager.markDirty();
    }

    /** Centra el elemento en la pantalla (horizontal y vertical). */
    public final void center(Minecraft mc) {
        float[] b = bounds(mc, true);
        moveTo(mc, (mc.getWindow().getGuiScaledWidth() - b[2]) / 2f, (mc.getWindow().getGuiScaledHeight() - b[3]) / 2f);
    }

    /** Devuelve posicion y escala a sus valores por defecto (no toca colores ni el interruptor). */
    public final void resetLayout() {
        x = defaultX;
        y = defaultY;
        scale.reset();
        ConfigManager.markDirty();
    }

    public final void render(GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();
        float f = factor();
        int w = boxWidth(mc, editing);
        int h = boxHeight(mc, editing);
        g.pose().pushMatrix();
        g.pose().translate(x * guiW, y * guiH);
        g.pose().scale(f, f);
        if (background.get()) {
            g.fill(0, 0, w, h, tint(0x78000000));
        }
        g.pose().pushMatrix();
        g.pose().translate((float) PAD, (float) PAD);
        drawContent(g, mc, editing);
        g.pose().popMatrix();
        g.pose().popMatrix();
    }

    @Override
    public void resetToDefaults() {
        super.resetToDefaults();
        x = defaultX;
        y = defaultY;
    }

    @Override
    protected void writeExtra(JsonObject o) {
        o.addProperty("x", x);
        o.addProperty("y", y);
    }

    @Override
    protected void readExtra(JsonObject o) {
        if (o.has("x") && o.get("x").isJsonPrimitive()) {
            x = Math.max(0f, Math.min(1f, o.get("x").getAsFloat()));
        }
        if (o.has("y") && o.get("y").isJsonPrimitive()) {
            y = Math.max(0f, Math.min(1f, o.get("y").getAsFloat()));
        }
    }
}
