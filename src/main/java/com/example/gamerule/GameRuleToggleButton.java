package com.example.gamerule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.world.GameRules;

public class GameRuleToggleButton extends ButtonWidget {
    private final GameRuleEntry gameRuleEntry;
    private final MinecraftClient client;

    public GameRuleToggleButton(GameRuleEntry gameRuleEntry, MinecraftClient client) {
        super(0, 0, 60, 24, Text.literal(""), button -> {}, DEFAULT_NARRATION_SUPPLIER);
        this.gameRuleEntry = gameRuleEntry;
        this.client = client;
        updateMessage();
    }

    private void updateMessage() {
        if (gameRuleEntry.isBoolean()) {
            boolean currentValue = gameRuleEntry.getBooleanValue();
            this.setMessage(Text.literal(currentValue ? "ON" : "OFF"));
        } else if (gameRuleEntry.isInteger()) {
            this.setMessage(Text.literal("Edit"));
        }
    }

    @Override
    public void onPress() {
        if (gameRuleEntry.isBoolean()) {
            toggleBooleanRule();
        } else if (gameRuleEntry.isInteger()) {
            // Open input screen for integer rules
            openIntegerInputScreen();
        }
    }

    private void openIntegerInputScreen() {
        if (client.currentScreen instanceof GameRuleScreen screen) {
            client.setScreen(new IntegerInputScreen(screen, gameRuleEntry));
        }
    }

    private void toggleBooleanRule() {
        if (client.getServer() == null || client.world == null) return;

        GameRules.BooleanRule rule = (GameRules.BooleanRule) gameRuleEntry.getRule();
        boolean newValue = !rule.get();

        // Direct access to game rules without command (works without cheats)
        updateGameRuleDirect(gameRuleEntry.getName(), String.valueOf(newValue));

        updateMessage();
    }

    private void updateGameRuleDirect(String ruleName, String value) {
        try {
            // Get the integrated server
            var server = client.getServer();
            if (server == null) return;

            // Get game rules from the server
            GameRules gameRules = server.getGameRules();

            // Find the game rule key
            GameRules.Key<?> key = GameRuleHelper.findKey(ruleName);

            if (key != null) {
                GameRules.Rule<?> rule = gameRules.get(key);

                // Update the rule directly without command
                if (rule instanceof GameRules.BooleanRule booleanRule) {
                    boolean boolValue = Boolean.parseBoolean(value);
                    booleanRule.set(boolValue, server);
                    GameRuleMod.LOGGER.info("✓ Updated gamerule {} to {} (without cheats)", ruleName, boolValue);
                } else if (rule instanceof GameRules.IntRule intRule) {
                    try {
                        int intValue = Integer.parseInt(value);
                        intRule.set(intValue, server);
                        GameRuleMod.LOGGER.info("✓ Updated gamerule {} to {} (without cheats)", ruleName, intValue);
                    } catch (NumberFormatException e) {
                        GameRuleMod.LOGGER.error("✗ Invalid integer value: {}", value);
                    }
                }
            } else {
                GameRuleMod.LOGGER.warn("✗ Game rule not found: {}", ruleName);
            }
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("✗ Failed to update game rule directly", e);
        }
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderWidget(context, mouseX, mouseY, delta);
    }

    // Add setter for width
    public void setWidth(int width) {
        this.width = width;
    }
}