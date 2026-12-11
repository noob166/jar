package com.bloxfruits;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public final class Tasks {
    public interface Task { boolean tick(MinecraftServer s); }

    private static final List<Task> ACTIVE = new ArrayList<>();
    private static final List<Task> ADD = new ArrayList<>();

    public static void add(Task t) { ADD.add(t); }

    public static void delay(int ticks, Runnable r) {
        int[] c = {ticks};
        add(s -> {
            if (c[0]-- <= 0) { r.run(); return true; }
            return false;
        });
    }

    public static void tick(MinecraftServer s) {
        ACTIVE.addAll(ADD);
        ADD.clear();
        ACTIVE.removeIf(t -> {
            try { return t.tick(s); } catch (Exception e) { e.printStackTrace(); return true; }
        });
    }

    public static void clear() { ACTIVE.clear(); ADD.clear(); }
}
