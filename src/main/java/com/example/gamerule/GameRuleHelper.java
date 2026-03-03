package com.example.gamerule;

import net.minecraft.world.GameRules;

/**
 * Helper class untuk mengakses game rule keys
 */
public class GameRuleHelper {

    /**
     * Mencari GameRules.Key berdasarkan nama
     * @param name Nama game rule
     * @return GameRules.Key atau null jika tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public static <T extends GameRules.Rule<T>> GameRules.Key<T> findKey(String name) {
        try {
            // Gunakan reflection untuk mengakses semua static fields di GameRules class
            for (java.lang.reflect.Field field : GameRules.class.getDeclaredFields()) {
                // Cek jika field adalah static dan tipenya GameRules.Key
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) &&
                        field.getType() == GameRules.Key.class) {

                    field.setAccessible(true);
                    GameRules.Key<?> key = (GameRules.Key<?>) field.get(null);

                    // Cek jika nama key cocok dengan yang dicari
                    if (key.getName().equals(name)) {
                        return (GameRules.Key<T>) key;
                    }
                }
            }
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("Error finding game rule key for: {}", name, e);
        }
        return null;
    }

    /**
     * Update game rule boolean tanpa perlu command atau cheat
     */
    public static boolean updateBooleanRule(GameRules gameRules, String ruleName, boolean value, net.minecraft.server.MinecraftServer server) {
        try {
            GameRules.Key<?> key = findKey(ruleName);
            if (key != null) {
                GameRules.Rule<?> rule = gameRules.get(key);
                if (rule instanceof GameRules.BooleanRule booleanRule) {
                    booleanRule.set(value, server);
                    return true;
                }
            }
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("Failed to update boolean rule: {}", ruleName, e);
        }
        return false;
    }

    /**
     * Update game rule integer tanpa perlu command atau cheat
     */
    public static boolean updateIntRule(GameRules gameRules, String ruleName, int value, net.minecraft.server.MinecraftServer server) {
        try {
            GameRules.Key<?> key = findKey(ruleName);
            if (key != null) {
                GameRules.Rule<?> rule = gameRules.get(key);
                if (rule instanceof GameRules.IntRule intRule) {
                    intRule.set(value, server);
                    return true;
                }
            }
        } catch (Exception e) {
            GameRuleMod.LOGGER.error("Failed to update int rule: {}", ruleName, e);
        }
        return false;
    }
}