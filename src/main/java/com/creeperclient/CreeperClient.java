package com.creeperclient;

import com.creeperclient.config.ConfigManager;
import com.creeperclient.gui.CreeperMenuScreen;
import com.creeperclient.gui.HudEditorScreen;
import com.creeperclient.hud.HudModule;
import com.creeperclient.modules.Module;
import com.creeperclient.modules.ModuleManager;
import com.creeperclient.utilities.Mc;
import com.creeperclient.utilities.Metrics;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CreeperClient implements ClientModInitializer {
    public static final String MOD_ID = "creeperclient";

    public static KeyMapping keyMenu;
    public static KeyMapping keyZoom;
    public static KeyMapping keyFreelook;
    public static KeyMapping keyHudEditor;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        ConfigManager.init();
        ModuleManager.init();
        ConfigManager.loadActive();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        keyMenu = new KeyMapping("key.creeperclient.menu", GLFW.GLFW_KEY_U, category);
        keyZoom = new KeyMapping("key.creeperclient.zoom", GLFW.GLFW_KEY_C, category);
        keyFreelook = new KeyMapping("key.creeperclient.freelook", GLFW.GLFW_KEY_LEFT_ALT, category);
        keyHudEditor = new KeyMapping("key.creeperclient.hudeditor", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
        KeyMappingHelper.registerKeyMapping(keyMenu);
        KeyMappingHelper.registerKeyMapping(keyZoom);
        KeyMappingHelper.registerKeyMapping(keyFreelook);
        KeyMappingHelper.registerKeyMapping(keyHudEditor);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (keyMenu.consumeClick()) {
                if (Mc.screen() == null) {
                    Mc.setScreen(new CreeperMenuScreen());
                }
            }
            while (keyHudEditor.consumeClick()) {
                if (Mc.screen() == null && client.player != null) {
                    Mc.setScreen(new HudEditorScreen());
                }
            }
            ModuleManager.tick(client);
            ConfigManager.tick();
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("hud"), CreeperClient::renderHud);

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save();
            ModuleManager.shutdown();
        });
    }

    private static void renderHud(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Metrics.onFrame(mc);
        if (Mc.hideGui() || mc.player == null) {
            return;
        }
        for (Module m : ModuleManager.all()) {
            if (m.enabled() && m instanceof HudModule hud) {
                hud.render(graphics, mc, false);
            }
        }
    }
}
