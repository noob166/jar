package com.bloxfruits;

import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class Net {
    public static final Identifier SKILL = new Identifier(BloxFruitsMod.ID, "skill");
    public static final Identifier STATE = new Identifier(BloxFruitsMod.ID, "state");
    public static final Identifier COOLDOWN = new Identifier(BloxFruitsMod.ID, "cooldown");

    public static void sendState(ServerPlayerEntity to, UUID subject) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(subject);
        buf.writeInt(Fruits.get(subject).id);
        buf.writeBoolean(Fruits.isTransformed(subject));
        ServerPlayNetworking.send(to, STATE, buf);
    }

    public static void broadcastState(MinecraftServer server, UUID subject) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) sendState(p, subject);
    }

    /** slot -1 = reset all */
    public static void sendCooldown(ServerPlayerEntity to, int slot, int ticks) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(slot);
        buf.writeInt(ticks);
        ServerPlayNetworking.send(to, COOLDOWN, buf);
    }
}
