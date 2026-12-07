package com.wolfdrache.salormurder.models;

public class PlayerSM {
    public enum PlayerMode {
        WAITING,
        PLAYING,
        SPECTATING,
        ENDING,
        EDIT
    }

    public enum Role {
        INNOCENT (true),
        MURDERER (false),
        DETECTIVE (true);

        public final boolean inno;
        Role(boolean inno) {
            this.inno = inno;
        }
    }

    public PlayerMode mode;
    public Role role = null;
    public boolean hasRandomKilled = false;

    public PlayerSM(PlayerMode mode) {
        this.mode = mode;
    }
}
