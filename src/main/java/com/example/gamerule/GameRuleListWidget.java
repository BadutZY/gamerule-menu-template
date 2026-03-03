package com.example.gamerule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.text.Text;
import java.util.List;

public class GameRuleListWidget extends AlwaysSelectedEntryListWidget<GameRuleListWidget.Entry> {
    private final List<GameRuleEntry> gameRuleEntries;

    public GameRuleListWidget(
            MinecraftClient client,
            int width,
            int height,
            int y,
            int itemHeight,
            List<GameRuleEntry> gameRuleEntries
    ) {
        super(client, width, height, y, itemHeight);
        this.gameRuleEntries = gameRuleEntries;

        // Add entries
        for (GameRuleEntry entry : gameRuleEntries) {
            this.addEntry(new Entry(entry, client));
        }
    }

    @Override
    public int getRowWidth() {
        return this.width - 40;
    }

    @Override
    protected int getScrollbarX() {
        return this.width - 10;
    }

    public class Entry extends AlwaysSelectedEntryListWidget.Entry<Entry> {
        private final GameRuleEntry gameRuleEntry;
        private final MinecraftClient client;
        private final GameRuleToggleButton toggleButton;

        public Entry(GameRuleEntry gameRuleEntry, MinecraftClient client) {
            this.gameRuleEntry = gameRuleEntry;
            this.client = client;
            this.toggleButton = new GameRuleToggleButton(gameRuleEntry, client);
        }

        @Override
        public void render(
                DrawContext context,
                int index,
                int y,
                int x,
                int entryWidth,
                int entryHeight,
                int mouseX,
                int mouseY,
                boolean hovered,
                float tickDelta
        ) {
            // Debug: Draw a visible background for the entire entry area
            int bgColor = hovered ? 0x50808080 : 0x30404040;
            context.fill(x, y, x + entryWidth, y + entryHeight, bgColor);

            // Format the game rule name
            String name = formatGameRuleName(gameRuleEntry.getName());

            // CRITICAL FIX: Render text directly without shadow first to debug
            // Use matrices and direct draw calls
            int textX = x + 10;
            int textY = y + 10;

            // Draw with BRIGHT white color - no shadow
            context.drawText(
                    client.textRenderer,
                    name,
                    textX,
                    textY,
                    0xFFFFFFFF,  // Full bright white with alpha
                    false  // No shadow
            );

            // Draw value/status
            String valueText = "";
            int valueColor = 0xFFFFFFFF;

            if (gameRuleEntry.isBoolean()) {
                boolean value = gameRuleEntry.getBooleanValue();
                valueText = value ? "ON" : "OFF";
                valueColor = value ? 0xFF00FF00 : 0xFFFF0000;
            } else if (gameRuleEntry.isInteger()) {
                valueText = String.valueOf(gameRuleEntry.getIntValue());
                valueColor = 0xFFFFAA00;
            }

            if (!valueText.isEmpty()) {
                int valueX = x + entryWidth - 180;
                context.drawText(
                        client.textRenderer,
                        valueText,
                        valueX,
                        textY,
                        valueColor,
                        false
                );
            }

            // Render button
            toggleButton.setX(x + entryWidth - 80);
            toggleButton.setY(y + 5);
            toggleButton.setWidth(70);
            toggleButton.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return toggleButton.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public Text getNarration() {
            return Text.literal(gameRuleEntry.getName());
        }

        private String formatGameRuleName(String name) {
            // Simple formatting
            StringBuilder result = new StringBuilder();
            boolean capitalizeNext = true;

            for (char c : name.toCharArray()) {
                if (c == '_' || c == '-') {
                    result.append(' ');
                    capitalizeNext = true;
                } else if (Character.isUpperCase(c) && result.length() > 0) {
                    result.append(' ').append(c);
                    capitalizeNext = false;
                } else if (capitalizeNext) {
                    result.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    result.append(c);
                }
            }

            return result.toString();
        }
    }
}