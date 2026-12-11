package com.bloxfruits;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class Commands {
    public static void register(CommandDispatcher<ServerCommandSource> d, CommandRegistryAccess access, CommandManager.RegistrationEnvironment env) {
        d.register(CommandManager.literal("bloxfruit")
                .requires(s -> s.hasPermissionLevel(2))
                .then(CommandManager.literal("kitsune").executes(c -> {
                    Fruits.give(c.getSource().getPlayerOrThrow(), FruitType.KITSUNE);
                    c.getSource().sendFeedback(() -> Text.literal("Kitsune"), false);
                    return 1;
                }))
                .then(CommandManager.literal("dragon").executes(c -> {
                    Fruits.give(c.getSource().getPlayerOrThrow(), FruitType.DRAGON);
                    c.getSource().sendFeedback(() -> Text.literal("Dragon"), false);
                    return 1;
                }))
                .then(CommandManager.literal("clear").executes(c -> {
                    Fruits.give(c.getSource().getPlayerOrThrow(), FruitType.NONE);
                    c.getSource().sendFeedback(() -> Text.literal("Cleared"), false);
                    return 1;
                })));
    }
}
