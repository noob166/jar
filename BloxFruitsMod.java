package com.bloxfruits;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public class BloxFruitsMod implements ModInitializer {
    public static final String ID = "bloxfruits";

    @Override
    public void onInitialize() {
        ModParticles.init();
        ModItems.init();

        ServerLifecycleEvents.SERVER_STARTED.register(Fruits::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> Fruits.save());
        ServerTickEvents.END_SERVER_TICK.register(Fruits::tick);

        ServerPlayNetworking.registerGlobalReceiver(Net.SKILL, (server, player, handler, buf, sender) -> {
            int slot = buf.readInt();
            server.execute(() -> Skills.use(player, slot));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.player;
            Fruits.onJoin(p);
            for (ServerPlayerEntity o : server.getPlayerManager().getPlayerList()) Net.sendState(p, o.getUuid());
            Net.broadcastState(server, p.getUuid());
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Fruits.onLeave(handler.player));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> {
            Fruits.onJoin(newP);
            Net.broadcastState(newP.getServer(), newP.getUuid());
        });

        CommandRegistrationCallback.EVENT.register(Commands::register);
    }
}
