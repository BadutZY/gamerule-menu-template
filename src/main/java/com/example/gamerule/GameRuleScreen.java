package com.example.gamerule;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.world.GameRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GameRuleScreen extends Screen {
    private final Screen parent;
    private GameRuleListWidget listWidget;
    private final List<GameRuleEntry> gameRuleEntries = new ArrayList<>();
    private final List<GameRuleEntry> filteredEntries = new ArrayList<>();
    private TextFieldWidget searchField;
    private String lastSearch = "";
    private boolean isServerWorld = false;

    public GameRuleScreen() {
        this(null);
    }

    public GameRuleScreen(Screen parent) {
        super(Text.translatable("screen.gamerule-menu.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        // Clear previous entries
        gameRuleEntries.clear();
        filteredEntries.clear();

        // Check if we're in singleplayer or multiplayer
        if (client != null) {
            isServerWorld = client.getServer() == null;

            if (!isServerWorld) {
                // Singleplayer: directly access game rules
                GameRules gameRules = client.getServer().getGameRules();
                loadGameRulesDirectly(gameRules);

                // Initially show all entries
                filteredEntries.addAll(gameRuleEntries);

                // Create search field
                searchField = new TextFieldWidget(
                        this.textRenderer,
                        this.width / 2 - 150,
                        40,
                        300,
                        20,
                        Text.literal("Search")
                );
                searchField.setPlaceholder(Text.literal("Search gamerules..."));
                searchField.setChangedListener(this::onSearchChanged);
                this.addSelectableChild(searchField);
                this.setInitialFocus(searchField);

                // Create list widget (positioned below search)
                listWidget = new GameRuleListWidget(
                        this.client,
                        this.width,
                        this.height - 100,
                        68,
                        36,
                        filteredEntries
                );
                this.addSelectableChild(listWidget);
            }
        }

        // Done button (centered)
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("gui.done"),
                button -> this.close()
        ).dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    private void loadGameRulesDirectly(GameRules gameRules) {
        gameRules.accept(new GameRules.Visitor() {
            @Override
            public <T extends GameRules.Rule<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                T rule = gameRules.get(key);
                gameRuleEntries.add(new GameRuleEntry(key, rule, type));
            }
        });
        GameRuleMod.LOGGER.info("Loaded {} gamerules directly (singleplayer)", gameRuleEntries.size());
    }

    private void onSearchChanged(String search) {
        lastSearch = search;
        filterEntries(search);
    }

    private void filterEntries(String search) {
        filteredEntries.clear();

        if (search.isEmpty()) {
            filteredEntries.addAll(gameRuleEntries);
        } else {
            String lowerSearch = search.toLowerCase(Locale.ROOT);
            for (GameRuleEntry entry : gameRuleEntries) {
                String name = entry.getName().toLowerCase(Locale.ROOT);
                String formatted = formatGameRuleName(entry.getName()).toLowerCase(Locale.ROOT);

                if (name.contains(lowerSearch) || formatted.contains(lowerSearch)) {
                    filteredEntries.add(entry);
                }
            }
        }

        // Recreate list widget with filtered entries only if list exists
        if (listWidget != null) {
            this.remove(listWidget);

            listWidget = new GameRuleListWidget(
                    this.client,
                    this.width,
                    this.height - 100,
                    68,
                    36,
                    filteredEntries
            );
            this.addSelectableChild(listWidget);

            // Re-focus search field after recreating list
            this.setFocused(searchField);
        }
    }

    private String formatGameRuleName(String name) {
        String formatted = name.replaceAll("([A-Z])", " $1")
                .replaceAll("_", " ")
                .trim();
        return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render background
        this.renderBackground(context, mouseX, mouseY, delta);

        // Show error message if on server
        if (isServerWorld) {
            // Draw error background
            context.fill(this.width / 2 - 150, this.height / 2 - 80,
                    this.width / 2 + 150, this.height / 2 + 80, 0xDD000000);

            // Explanation
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    "✗",
                    this.width / 2,
                    this.height / 2 - 10,
                    0xC20215
            );

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    "This mod is not compatible on servers.",
                    this.width / 2,
                    this.height / 2 + 15,
                    0xC20215
            );
        } else {
            // Normal rendering for singleplayer
            // Render list widget FIRST (so it's behind search field)
            if (listWidget != null) {
                listWidget.render(context, mouseX, mouseY, delta);
            }

            // Render title
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    this.title,
                    this.width / 2,
                    12,
                    0xFFFFFF
            );

            // Render result count
            if (!lastSearch.isEmpty()) {
                String resultText = filteredEntries.size() + " results";
                context.drawTextWithShadow(
                        this.textRenderer,
                        resultText,
                        this.width / 2 - 150,
                        28,
                        0xAAAAAA
                );
            }

            // Show singleplayer info with cheat status
            boolean cheatsEnabled = client.getServer() != null && client.getServer().isSingleplayer() &&
                    client.getServer().getSaveProperties().areCommandsAllowed();

            String statusText = cheatsEnabled ? "Cheats: ON" : "Cheats: OFF";
            int statusColor = cheatsEnabled ? 0x55FF55 : 0xFFAA00;

            context.drawTextWithShadow(
                    this.textRenderer,
                    statusText,
                    this.width / 2 + 155 - client.textRenderer.getWidth(statusText),
                    28,
                    statusColor
            );

            // Show info that mod works without cheats
            if (!cheatsEnabled) {
                String infoText = "✓ No cheats required";
                context.drawCenteredTextWithShadow(
                        this.textRenderer,
                        infoText,
                        this.width / 2,
                        this.height - 48,
                        0x55FF55
                );
            }

            // Render search field LAST (so it's on top and clickable)
            if (searchField != null) {
                searchField.render(context, mouseX, mouseY, delta);
            }
        }

        // Render widgets (buttons)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isServerWorld && searchField != null && searchField.mouseClicked(mouseX, mouseY, button)) {
            this.setFocused(searchField);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isServerWorld && searchField != null && searchField.isFocused()) {
            if (searchField.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!isServerWorld && searchField != null && searchField.isFocused()) {
            if (searchField.charTyped(chr, modifiers)) {
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }
}