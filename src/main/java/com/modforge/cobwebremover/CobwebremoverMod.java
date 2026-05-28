package com.modforge.cobwebremover;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CobwebremoverMod implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("cobwebremover");

    public static volatile boolean XRAY_ENABLED = false;

    public static KeyBinding OPEN_MENU_KEY;

    @Override
    public void onInitializeClient() {
        try {
            // KeyBinding constructor expects a String "translationKey" and a KeyBinding.Category.
            // Use a vanilla category to stay compatible across mappings/versions.
            OPEN_MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.cobwebremover.open_menu",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_KP_MULTIPLY,
                    KeyBinding.Category.MISC
            ));

            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                try {
                    if (client == null || client.player == null) return;
                    while (OPEN_MENU_KEY.wasPressed()) {
                        client.setScreen(new CobwebremoverModScreen());
                    }
                } catch (Throwable t) {
                    LOGGER.error("Cobwebremover tick handler failed", t);
                }
            });
        } catch (Throwable t) {
            LOGGER.error("Failed to initialize Cobwebremover client mod", t);
        }
    }
}

class CobwebremoverModScreen extends Screen {
    protected CobwebremoverModScreen() {
        super(Text.literal("Cobweb Remover"));
    }

    @Override
    protected void init() {
        try {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("XRAY"), btn -> {
                try {
                    CobwebremoverMod.XRAY_ENABLED = !CobwebremoverMod.XRAY_ENABLED;
                    btn.setMessage(Text.literal(CobwebremoverMod.XRAY_ENABLED ? "XRAY: ON" : "XRAY"));
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.worldRenderer != null) mc.worldRenderer.reload();
                } catch (Throwable t) {
                    LoggerFactory.getLogger("cobwebremover").error("Button handler failed", t);
                }
            }).dimensions(8, 8, 80, 20).build());
        } catch (Throwable t) {
            LoggerFactory.getLogger("cobwebremover").error("Screen init failed", t);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        try {
            this.renderBackground(ctx, mouseX, mouseY, delta);
            super.render(ctx, mouseX, mouseY, delta);
            ctx.drawTextWithShadow(this.textRenderer, this.title,
                    this.width / 2 - this.textRenderer.getWidth(this.title) / 2, 30, 0xFFFFFF);
        } catch (Throwable t) {
            LoggerFactory.getLogger("cobwebremover").error("Screen render failed", t);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
