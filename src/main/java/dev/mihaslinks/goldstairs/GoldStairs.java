package dev.mihaslinks.goldstairs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.chat.Component;

import com.mojang.brigadier.arguments.StringArgumentType;

import static net.minecraft.commands.Commands.literal;

public class GoldStairs implements ModInitializer {
    public static final String MOD_ID = "goldstairs";
    public static final Identifier GOLDSTAIRS_ID = id("goldstairs");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, GOLDSTAIRS_ID);
    private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, GOLDSTAIRS_ID);

    public static final Block GOLDSTAIRS_BLOCK = Registry.register(
            BuiltInRegistries.BLOCK,
            BLOCK_KEY,
            new GoldStairsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).setId(BLOCK_KEY))
    );

    public static final Item GOLDSTAIRS_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ITEM_KEY,
            new BlockItem(GOLDSTAIRS_BLOCK, new Item.Properties().setId(ITEM_KEY))
    );

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("goldstairs")
                .executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    player.getInventory().add(new net.minecraft.world.item.ItemStack(GOLDSTAIRS_ITEM));
                    context.getSource().sendSuccess(() -> Component.literal("GoldStairs block added to your inventory."), false);
                    return 1;
                })
            )
        );

        ServerTickEvents.END_SERVER_TICK.register(StairBuilder::tick);
    }
}
