package com.bloxfruits;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class ModItems {
    public static final Item KITSUNE = new FruitItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC), FruitType.KITSUNE);
    public static final Item DRAGON = new FruitItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC), FruitType.DRAGON);

    public static void init() {
        Registry.register(Registries.ITEM, new Identifier(BloxFruitsMod.ID, "kitsune_fruit"), KITSUNE);
        Registry.register(Registries.ITEM, new Identifier(BloxFruitsMod.ID, "dragon_fruit"), DRAGON);
        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(KITSUNE))
                .displayName(Text.translatable("itemGroup.bloxfruits"))
                .entries((ctx, entries) -> { entries.add(KITSUNE); entries.add(DRAGON); })
                .build();
        Registry.register(Registries.ITEM_GROUP, new Identifier(BloxFruitsMod.ID, "main"), group);
    }
}
