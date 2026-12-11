package com.bloxfruits.client;

import com.bloxfruits.FruitType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class Hud {
    private static final String[] K_NORMAL = {"Azure Slash", "Tails of Burning Agony", "Fox Fire Disruption", "Kitsune Form", "Azure Flash"};
    private static final String[] K_FORM = {"Foxfire Barrage", "Kitsune Rush", "Nine-Tail Disruption", "Normal Form", "Spirit Flare"};
    private static final String[] D_NORMAL = {"Heatwave Cannon", "Infernal Pincer", "Scorching Downfall", "Imperial Evolution", "Draconic Soar"};
    private static final String[] D_FORM = {"Dragon Breath", "Infernal Pincer+", "Scorching Downfall+", "Normal Form", "Draconic Soar+"};

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        FruitType f = ClientState.fruit(mc.player.getUuid());
        if (f == FruitType.NONE) return;
        boolean tf = ClientState.TF.contains(mc.player.getUuid());
        String[] names = f == FruitType.KITSUNE ? (tf ? K_FORM : K_NORMAL) : (tf ? D_FORM : D_NORMAL);
        int accent = f == FruitType.KITSUNE ? 0x55D8FF : 0xFF8A3C;
        TextRenderer tr = mc.textRenderer;
        int x = 8;
        int y = mc.getWindow().getScaledHeight() / 2 - 30;
        MutableText title = Text.translatable(f == FruitType.KITSUNE ? "fruit.bloxfruits.kitsune" : "fruit.bloxfruits.dragon");
        if (tf) title.append(" - ").append(Text.translatable("form.bloxfruits.transformed"));
        ctx.drawText(tr, title, x, y, accent, true);
        long now = mc.world.getTime();
        for (int i = 0; i < 5; i++) {
            int ly = y + 14 + i * 13;
            long rem = ClientState.CD_END[i] - now;
            boolean ready = rem <= 0;
            String key = BloxFruitsClient.KEYS[i].getBoundKeyLocalizedText().getString();
            String line = "[" + key + "] " + names[i] + (ready ? "" : String.format("  %.1fs", rem / 20.0));
            ctx.drawText(tr, line, x, ly, ready ? 0xFFFFFF : 0x888888, true);
            int w = 100;
            ctx.fill(x, ly + 10, x + w, ly + 11, 0x66000000);
            float prog = ready || ClientState.CD_MAX[i] <= 0 ? 1f : 1f - (float) rem / ClientState.CD_MAX[i];
            ctx.fill(x, ly + 10, x + (int) (w * Math.max(0f, Math.min(1f, prog))), ly + 11, 0xFF000000 | accent);
        }
    }
}
