package com.example.gamerule;

import net.minecraft.world.GameRules;

public class GameRuleEntry {
    private final GameRules.Key<?> key;
    private final GameRules.Rule<?> rule;
    private final GameRules.Type<?> type;

    public <T extends GameRules.Rule<T>> GameRuleEntry(
            GameRules.Key<T> key,
            T rule,
            GameRules.Type<T> type
    ) {
        this.key = key;
        this.rule = rule;
        this.type = type;
    }

    public String getName() {
        return key.getName();
    }

    public GameRules.Key<?> getKey() {
        return key;
    }

    public GameRules.Rule<?> getRule() {
        return rule;
    }

    public GameRules.Type<?> getType() {
        return type;
    }

    public boolean isBoolean() {
        return rule instanceof GameRules.BooleanRule;
    }

    public boolean isInteger() {
        return rule instanceof GameRules.IntRule;
    }

    public String getCurrentValue() {
        return rule.toString();
    }

    public boolean getBooleanValue() {
        if (rule instanceof GameRules.BooleanRule booleanRule) {
            return booleanRule.get();
        }
        return false;
    }

    public int getIntValue() {
        if (rule instanceof GameRules.IntRule intRule) {
            return intRule.get();
        }
        return 0;
    }
}