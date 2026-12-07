package com.wolfdrache.salormurder.models;

public class ConfigModes {
    public enum Time {
        LOBBY,
        BEFORE_START,
        END,
        TRIDENT_RELOAD,
        LOOT_CHEST_REFILL
    }
    public enum Coins {
        MURDER_KILL_DETECTIVE,
        MURDER_KILL_INNO,
        KILL_MURDER,
        RANDOM_KILL,
        MURDER_WIN,
        INNO_WIN
    }
}
