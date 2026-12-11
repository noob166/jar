package com.bloxfruits;

import net.minecraft.server.network.ServerPlayerEntity;

public final class Skills {
    // cooldown ticks [fruit id][slot]  slots: Z, X, C, V, R
    private static final int[][] CD = {
            {0, 0, 0, 0, 0},
            {100, 160, 200, 60, 240},   // Kitsune
            {140, 160, 280, 60, 200}    // Dragon
    };

    public static void use(ServerPlayerEntity p, int slot) {
        if (slot < 0 || slot > 4) return;
        FruitType f = Fruits.get(p);
        if (f == FruitType.NONE || !p.isAlive() || p.isSpectator()) return;
        int now = p.getServer().getTicks();
        int[] cd = Fruits.cd(p);
        if (now < cd[slot]) return;
        boolean tf = Fruits.isTransformed(p);
        boolean ok = f == FruitType.KITSUNE ? KitsuneSkills.use(p, slot, tf) : DragonSkills.use(p, slot, tf);
        if (!ok) return;
        int ticks = CD[f.id][slot];
        if (tf && slot != 3) ticks = (int) (ticks * 1.2);
        cd[slot] = now + ticks;
        Net.sendCooldown(p, slot, ticks);
    }
}
