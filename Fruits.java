package com.bloxfruits;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

public final class Fruits {
    private static final Map<UUID, FruitType> OWNED = new HashMap<>();
    private static final Set<UUID> TRANSFORMED = new HashSet<>();
    private static final Map<UUID, int[]> CD = new HashMap<>();
    private static final Map<UUID, Integer> NOFALL = new HashMap<>();
    private static Path file;

    public static void load(MinecraftServer s) {
        OWNED.clear(); TRANSFORMED.clear(); CD.clear(); NOFALL.clear(); Tasks.clear();
        file = s.getSavePath(WorldSavePath.ROOT).resolve("bloxfruits.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                Properties pr = new Properties();
                pr.load(in);
                for (String k : pr.stringPropertyNames()) {
                    try { OWNED.put(UUID.fromString(k), FruitType.byId(Integer.parseInt(pr.getProperty(k)))); }
                    catch (Exception ignored) { }
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    public static void save() {
        if (file == null) return;
        Properties pr = new Properties();
        OWNED.forEach((k, v) -> { if (v != FruitType.NONE) pr.setProperty(k.toString(), Integer.toString(v.id)); });
        try (OutputStream out = Files.newOutputStream(file)) { pr.store(out, "Blox Fruits data"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static FruitType get(UUID id) { return OWNED.getOrDefault(id, FruitType.NONE); }
    public static FruitType get(ServerPlayerEntity p) { return get(p.getUuid()); }
    public static boolean isTransformed(UUID id) { return TRANSFORMED.contains(id); }
    public static boolean isTransformed(ServerPlayerEntity p) { return TRANSFORMED.contains(p.getUuid()); }
    public static int[] cd(ServerPlayerEntity p) { return CD.computeIfAbsent(p.getUuid(), k -> new int[5]); }

    public static void give(ServerPlayerEntity p, FruitType t) {
        if (isTransformed(p)) setTransformed(p, false);
        if (t == FruitType.NONE) OWNED.remove(p.getUuid()); else OWNED.put(p.getUuid(), t);
        CD.remove(p.getUuid());
        Net.sendCooldown(p, -1, 0);
        Net.broadcastState(p.getServer(), p.getUuid());
        save();
    }

    public static void setTransformed(ServerPlayerEntity p, boolean on) {
        if (on) TRANSFORMED.add(p.getUuid()); else TRANSFORMED.remove(p.getUuid());
        applyAbilities(p, on);
        Net.broadcastState(p.getServer(), p.getUuid());
    }

    public static void applyAbilities(ServerPlayerEntity p, boolean on) {
        var ab = p.getAbilities();
        if (on) {
            ab.allowFlying = true;
            ab.setFlySpeed(0.09f);
        } else {
            ab.setFlySpeed(0.05f);
            if (!p.isCreative() && !p.isSpectator()) { ab.allowFlying = false; ab.flying = false; }
        }
        p.sendAbilitiesUpdate();
    }

    public static void onJoin(ServerPlayerEntity p) {
        TRANSFORMED.remove(p.getUuid());
        CD.remove(p.getUuid());
        NOFALL.remove(p.getUuid());
        applyAbilities(p, false);
    }

    public static void onLeave(ServerPlayerEntity p) {
        TRANSFORMED.remove(p.getUuid());
        applyAbilities(p, false);
        save();
    }

    public static void noFall(ServerPlayerEntity p, int ticks) {
        NOFALL.put(p.getUuid(), p.getServer().getTicks() + ticks);
    }

    public static void tick(MinecraftServer s) {
        Tasks.tick(s);
        int now = s.getTicks();
        for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
            UUID id = p.getUuid();
            if (!p.isAlive()) {
                if (TRANSFORMED.contains(id)) setTransformed(p, false);
                continue;
            }
            Integer nf = NOFALL.get(id);
            if (nf != null) {
                p.fallDistance = 0;
                if (now > nf && p.isOnGround()) NOFALL.remove(id);
            }
            if (TRANSFORMED.contains(id)) {
                FruitType t = get(id);
                if (now % 10 == 0) {
                    if (t == FruitType.KITSUNE)
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 30, 1, true, false, false));
                    else
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 0, true, false, false));
                }
                if (now % 20 == 0 && !p.getAbilities().allowFlying) applyAbilities(p, true);
                Aura.tick(p, t, now);
            }
        }
    }
}
