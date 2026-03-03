package com.example.gamerule;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class GameRuleMenuClient implements ClientModInitializer {
    private static KeyBinding openGameruleMenuKey;

    @Override
    public void onInitializeClient() {
        GameRuleMod.LOGGER.info("=====================================");
        GameRuleMod.LOGGER.info("Initializing Gamerule Menu Client");
        GameRuleMod.LOGGER.info("=====================================");

        try {
            // Register keybinding
            GameRuleMod.LOGGER.info("Registering keybinding...");
            openGameruleMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.gamerule-menu.open",
                    InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_G,
                    "category.gamerule-menu"
            ));
            GameRuleMod.LOGGER.info("✓ Keybinding registered (Key: G)");

            // Register client tick event to check for key press
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                while (openGameruleMenuKey.wasPressed()) {
                    if (client.world != null && client.player != null) {
                        GameRuleMod.LOGGER.info("Opening gamerule menu...");
                        client.setScreen(new GameRuleScreen());
                    }
                }
            });
            GameRuleMod.LOGGER.info("✓ Client tick event registered");

            GameRuleMod.LOGGER.info("=====================================");
            GameRuleMod.LOGGER.info("✓ Gamerule Menu Client initialized successfully!");
            GameRuleMod.LOGGER.info("  → Press 'G' key to open gamerule menu");
            GameRuleMod.LOGGER.info("  → Only works in Singleplayer");
            GameRuleMod.LOGGER.info("=====================================");
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("✗ Failed to initialize Gamerule Menu Client", e);
            throw new RuntimeException("Gamerule Menu Client initialization failed", e);
        }
    }

    public static KeyBinding getOpenGameruleMenuKey() {
        return openGameruleMenuKey;
    }
}