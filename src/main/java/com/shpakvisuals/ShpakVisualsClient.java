package com.shpakvisuals;

import com.shpakvisuals.config.ShpakVisualsConfig;
import com.shpakvisuals.effects.AmbientEffects;
import com.shpakvisuals.screen.ShpakVisualsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ShpakVisualsClient implements ClientModInitializer {
    public static ShpakVisualsConfig CONFIG;
    private static KeyBinding openSettingsKey;

    @Override
    public void onInitializeClient() {
        CONFIG = ShpakVisualsConfig.load();

        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shpakvisuals.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.shpakvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(ShpakVisualsClient::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        while (openSettingsKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new ShpakVisualsScreen());
            }
        }
        AmbientEffects.tick(client);
    }
}
