package com.example.gamerule;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameRuleMod implements ModInitializer {
    public static final String MOD_ID = "gamerule-menu";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("=====================================");
        LOGGER.info("Initializing Gamerule Menu Mod v1.0.0 (Client Only)");
        LOGGER.info("=====================================");
        LOGGER.info("✓ This mod only works in Singleplayer");
        LOGGER.info("✓ Server compatibility has been removed");
        LOGGER.info("=====================================");
    }
}