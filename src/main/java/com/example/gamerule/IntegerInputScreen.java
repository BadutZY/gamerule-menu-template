package com.example.gamerule;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.world.GameRules;

public class IntegerInputScreen extends Screen {
    private final Screen parent;
    private final GameRuleEntry gameRuleEntry;
    private TextFieldWidget valueField;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;
    private ButtonWidget incrementButton;
    private ButtonWidget decrementButton;
    private String errorMessage = "";

    public IntegerInputScreen(Screen parent, GameRuleEntry gameRuleEntry) {
        super(Text.literal("Edit " + formatGameRuleName(gameRuleEntry.getName())));
        this.parent = parent;
        this.gameRuleEntry = gameRuleEntry;
    }

    @Override
    protected void init() {
        super.init();

        int centerY = this.height / 2;

        // Create text field for value input
        valueField = new TextFieldWidget(
                this.textRenderer,
                this.width / 2 - 100,
                centerY - 10,
                200,
                20,
                Text.literal("Value")
        );
        valueField.setMaxLength(10);
        valueField.setText(String.valueOf(gameRuleEntry.getIntValue()));
        valueField.setChangedListener(text -> {
            errorMessage = "";
            // Validate input is numeric
            if (!text.isEmpty() && !text.equals("-")) {
                try {
                    Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    errorMessage = "Invalid number";
                    valueField.setText(text.substring(0, Math.max(0, text.length() - 1)));
                }
            }
        });
        this.addSelectableChild(valueField);
        this.setInitialFocus(valueField);

        // Increment button (+10)
        incrementButton = ButtonWidget.builder(
                Text.literal("+10"),
                button -> {
                    try {
                        int current = Integer.parseInt(valueField.getText().isEmpty() ? "0" : valueField.getText());
                        valueField.setText(String.valueOf(current + 10));
                    } catch (Exception e) {
                        errorMessage = "Invalid value";
                    }
                }
        ).dimensions(this.width / 2 + 105, centerY - 10, 40, 20).build();
        this.addDrawableChild(incrementButton);

        // Decrement button (-10)
        decrementButton = ButtonWidget.builder(
                Text.literal("-10"),
                button -> {
                    try {
                        int current = Integer.parseInt(valueField.getText().isEmpty() ? "0" : valueField.getText());
                        valueField.setText(String.valueOf(Math.max(0, current - 10)));
                    } catch (Exception e) {
                        errorMessage = "Invalid value";
                    }
                }
        ).dimensions(this.width / 2 - 145, centerY - 10, 40, 20).build();
        this.addDrawableChild(decrementButton);

        // Done button
        doneButton = ButtonWidget.builder(
                Text.translatable("gui.done"),
                button -> {
                    if (!valueField.getText().isEmpty() && !valueField.getText().equals("-")) {
                        try {
                            int newValue = Integer.parseInt(valueField.getText());
                            updateGameRule(newValue);
                            this.close();
                        } catch (NumberFormatException e) {
                            errorMessage = "Invalid number format";
                        }
                    } else {
                        errorMessage = "Please enter a value";
                    }
                }
        ).dimensions(this.width / 2 - 105, centerY + 25, 100, 20).build();
        this.addDrawableChild(doneButton);

        // Cancel button
        cancelButton = ButtonWidget.builder(
                Text.translatable("gui.cancel"),
                button -> this.close()
        ).dimensions(this.width / 2 + 5, centerY + 25, 100, 20).build();
        this.addDrawableChild(cancelButton);
    }

    private void updateGameRule(int newValue) {
        if (client == null || client.getServer() == null) return;

        try {
            // Get the integrated server
            var server = client.getServer();

            // Get game rules from the server
            GameRules gameRules = server.getGameRules();

            // Update directly without command (works without cheats)
            boolean success = GameRuleHelper.updateIntRule(gameRules, gameRuleEntry.getName(), newValue, server);

            if (success) {
                GameRuleMod.LOGGER.info("✓ Successfully updated {} to {} (without cheats)",
                        gameRuleEntry.getName(), newValue);
            } else {
                GameRuleMod.LOGGER.error("✗ Failed to update {}", gameRuleEntry.getName());
            }
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("✗ Error updating game rule", e);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render solid background instead of blur
        context.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);

        // Draw panel background
        int panelX = this.width / 2 - 160;
        int panelY = this.height / 2 - 60;
        int panelWidth = 320;
        int panelHeight = 120;

        // Panel shadow
        context.fill(panelX + 2, panelY + 2, panelX + panelWidth + 2, panelY + panelHeight + 2, 0x80000000);
        // Panel background
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF2D2D2D);
        // Panel border
        context.drawBorder(panelX, panelY, panelWidth, panelHeight, 0xFF555555);

        // Render title
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                this.height / 2 - 45,
                0xFFFFFF
        );

        // Render current value label
        String currentLabel = "Current: " + gameRuleEntry.getIntValue();
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                currentLabel,
                this.width / 2,
                this.height / 2 - 28,
                0xAAAAAA
        );

        // Render text field
        valueField.render(context, mouseX, mouseY, delta);

        // Render error message
        if (!errorMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    errorMessage,
                    this.width / 2,
                    this.height / 2 + 12,
                    0xFF5555
            );
        }

        // Render buttons
        super.render(context, mouseX, mouseY, delta);

        // Render helper text - show that cheats are not required
        String helperText = "✓ Works without cheats enabled";
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                helperText,
                this.width / 2,
                this.height / 2 + 52,
                0x55FF55
        );
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Use solid dark background instead of blur
        context.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String formatGameRuleName(String name) {
        String formatted = name.replaceAll("([A-Z])", " $1")
                .replaceAll("_", " ")
                .trim();
        return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
    }
}