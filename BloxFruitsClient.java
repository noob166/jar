package com.bloxfruits.client;

import com.bloxfruits.ModParticles;
import com.bloxfruits.Net;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class BloxFruitsClient implements ClientModInitializer {
    public static final KeyBinding[] KEYS = new KeyBinding[5];

    @Override
    public void onInitializeClient() {
        ParticleFactoryRegistry pr = ParticleFactoryRegistry.getInstance();
        pr.register(ModParticles.AZURE_FLAME, sp -> new BloxParticle.Factory(sp, 0.42f, 22, 0.002f));
        pr.register(ModParticles.AZURE_SPARK, sp -> new BloxParticle.Factory(sp, 0.22f, 26, 0.003f));
        pr.register(ModParticles.DRAGON_FLAME, sp -> new BloxParticle.Factory(sp, 0.5f, 22, 0.003f));
        pr.register(ModParticles.DRAGON_EMBER, sp -> new BloxParticle.Factory(sp, 0.2f, 30, 0.004f));

        int[] defaults = {GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_R};
        for (int i = 0; i < 5; i++) {
            KEYS[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.bloxfruits.skill_" + (i + 1), InputUtil.Type.KEYSYM, defaults[i], "key.categories.bloxfruits"));
        }

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (c.player == null) return;
            for (int i = 0; i < 5; i++) {
                while (KEYS[i].wasPressed()) {
                    if (c.currentScreen == null && ClientState.fruit(c.player.getUuid()) != com.bloxfruits.FruitType.NONE) {
                        PacketByteBuf buf = PacketByteBufs.create();
                        buf.writeInt(i);
                        ClientPlayNetworking.send(Net.SKILL, buf);
                    }
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(Net.STATE, (client, handler, buf, sender) -> {
            UUID id = buf.readUuid();
            int fruit = buf.readInt();
            boolean tf = buf.readBoolean();
            client.execute(() -> {
                ClientState.FRUIT.put(id, fruit);
                if (tf) ClientState.TF.add(id); else ClientState.TF.remove(id);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(Net.COOLDOWN, (client, handler, buf, sender) -> {
            int slot = buf.readInt();
            int ticks = buf.readInt();
            client.execute(() -> {
                if (client.world == null) return;
                if (slot < 0) {
                    java.util.Arrays.fill(ClientState.CD_END, 0);
                    java.util.Arrays.fill(ClientState.CD_MAX, 0);
                } else {
                    ClientState.CD_END[slot] = client.world.getTime() + ticks;
                    ClientState.CD_MAX[slot] = ticks;
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.clear());
        HudRenderCallback.EVENT.register(Hud::render);

        EntityModelLayerRegistry.registerModelLayer(FormsFeature.LAYER, FormsFeature::createModelData);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer per) {
                helper.register(new FormsFeature(per, context.getModelLoader()));
            }
        });
    }
}
