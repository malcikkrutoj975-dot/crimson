package com.example.crimsonstorm;

import com.example.crimsonstorm.network.CrimsonNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CrimsonStormClient implements ClientModInitializer {

    private static KeyBinding stormKey;
    private static KeyBinding blitzKey;
    private static KeyBinding cataclysmKey;
    private static KeyBinding timeStopKey;

    public static int clientTimeStopTicks = 0;

    @Override
    public void onInitializeClient() {
        stormKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.storm",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.crimsonstorm.keys"
        ));

        blitzKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.blitz",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.crimsonstorm.keys"
        ));

        cataclysmKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.cataclysm",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.crimsonstorm.keys"
        ));

        timeStopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.timestop",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "category.crimsonstorm.keys"
        ));

        ClientPlayNetworking.registerGlobalReceiver(CrimsonNetworking.TimeStopSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                clientTimeStopTicks = payload.remainingTicks();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (clientTimeStopTicks > 0) {
                clientTimeStopTicks--;
            }

            if (client.player == null) return;

            while (stormKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(1));
            }
            while (blitzKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(2));
            }
            while (cataclysmKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(3));
            }
            while (timeStopKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(4));
            }
        });

        // Fullscreen crimson world tint during Time Stop
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (clientTimeStopTicks > 0) {
                int w = drawContext.getScaledWindowWidth();
                int h = drawContext.getScaledWindowHeight();
                // Deep crimson overlay across the entire screen
                drawContext.fill(0, 0, w, h, 0x58B80014);
                // Darker crimson border vignette
                drawContext.fill(0, 0, w, 12, 0x8866000A);
                drawContext.fill(0, h - 12, w, h, 0x8866000A);
            }
        });
    }
}
