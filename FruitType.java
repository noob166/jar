package com.bloxfruits;

public enum FruitType {
    NONE(0), KITSUNE(1), DRAGON(2);
    public final int id;
    FruitType(int id) { this.id = id; }
    public static FruitType byId(int id) {
        for (FruitType t : values()) if (t.id == id) return t;
        return NONE;
    }
}
