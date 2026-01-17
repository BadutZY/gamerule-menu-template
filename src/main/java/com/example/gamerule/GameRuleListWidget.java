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

    @Override
    protected void drawSelectionHighlight(DrawContext context, int y, int entryWidth, int entryHeight, int borderColor, int fillColor) {
        // Custom selection highlight with better visibility
        int x1 = this.getRowLeft() - 2;
        int x2 = this.getRowLeft() + entryWidth + 2;
        context.fill(x1, y - 2, x2, y + entryHeight + 2, 0x40FFFFFF);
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
            // Draw background for better visibility
            if (hovered) {
                context.fill(x, y, x + entryWidth, y + entryHeight, 0x30FFFFFF);
            }

            // Draw game rule name (larger font simulation via scale)
            String name = formatGameRuleName(gameRuleEntry.getName());

            // Calculate text width to determine if we need to truncate
            int maxTextWidth = entryWidth - 100;
            String displayName = name;
            if (client.textRenderer.getWidth(name) > maxTextWidth) {
                // Truncate with ellipsis
                while (client.textRenderer.getWidth(displayName + "...") > maxTextWidth && displayName.length() > 0) {
                    displayName = displayName.substring(0, displayName.length() - 1);
                }
                displayName = displayName + "...";
            }

            // Draw name with shadow for better visibility
            context.drawTextWithShadow(
                    client.textRenderer,
                    displayName,
                    x + 8,
                    y + 8,
                    0xFFFFFF
            );

            // Draw current value with color coding
            if (gameRuleEntry.isBoolean()) {
                boolean value = gameRuleEntry.getBooleanValue();
                String status = value ? "✓ ON" : "✗ OFF";
                int color = value ? 0x00FF00 : 0xFF5555;

                // Position status text to avoid overlap with button
                int valueX = x + entryWidth - 140;
                context.drawTextWithShadow(
                        client.textRenderer,
                        status,
                        valueX,
                        y + 8,
                        color
                );
            } else if (gameRuleEntry.isInteger()) {
                String value = String.valueOf(gameRuleEntry.getIntValue());

                // Position value text to avoid overlap with button
                int valueX = x + entryWidth - 140;
                context.drawTextWithShadow(
                        client.textRenderer,
                        "Value: " + value,
                        valueX,
                        y + 8,
                        0xFFAA00
                );
            }

            // Position toggle button (with proper spacing from value text)
            toggleButton.setX(x + entryWidth - 70);
            toggleButton.setY(y + 6);
            toggleButton.setWidth(60);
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
            // Convert camelCase or snake_case to readable format
            String formatted = name.replaceAll("([A-Z])", " $1")
                    .replaceAll("_", " ")
                    .trim();

            // Capitalize first letter
            if (formatted.length() > 0) {
                formatted = formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            }

            return formatted;
        }
    }
}