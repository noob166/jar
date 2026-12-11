package com.bloxfruits;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class FruitItem extends Item {
    private final FruitType type;

    public FruitItem(Settings settings, FruitType type) {
        super(settings);
        this.type = type;
    }

    @Override public UseAction getUseAction(ItemStack stack) { return UseAction.EAT; }
    @Override public int getMaxUseTime(ItemStack stack) { return 40; }
    @Override public boolean hasGlint(ItemStack stack) { return true; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && user instanceof ServerPlayerEntity sp && Fruits.get(sp) != FruitType.NONE) {
            sp.sendMessage(Text.translatable("message.bloxfruits.already"), true);
            return TypedActionResult.fail(user.getStackInHand(hand));
        }
        return ItemUsage.consumeHeldItem(world, user, hand);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!world.isClient && user instanceof ServerPlayerEntity sp && Fruits.get(sp) == FruitType.NONE) {
            Fruits.give(sp, type);
            Aura.awaken(sp, type);
            sp.sendMessage(Text.translatable(type == FruitType.KITSUNE ? "message.bloxfruits.ate_kitsune" : "message.bloxfruits.ate_dragon"), true);
            if (!sp.isCreative()) stack.decrement(1);
        }
        return stack;
    }
}
