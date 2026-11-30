package io.github.horizongit228.megaend;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public final class EndStoneBuilding {
    public static final List<Item> ITEMS = new ArrayList<>();
    private static AbstractBlock.Settings settings() { return AbstractBlock.Settings.copy(Blocks.END_STONE); }
    private static Block add(String name, Block block) {
        Identifier id = Identifier.of("mega_end", name);
        Registry.register(Registries.BLOCK, id, block);
        ITEMS.add(Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings())));
        return block;
    }
    public static void register() {
        add("end_stone_stairs", new StairsBlock(Blocks.END_STONE.getDefaultState(), settings()));
        add("end_stone_slab", new SlabBlock(settings()));
        add("end_stone_wall", new WallBlock(settings()));
        add("end_stone_button", new ButtonBlock(BlockSetType.STONE, 20, AbstractBlock.Settings.copy(Blocks.STONE_BUTTON)));
        add("end_stone_pressure_plate", new PressurePlateBlock(BlockSetType.STONE, AbstractBlock.Settings.copy(Blocks.STONE_PRESSURE_PLATE)));
        Block POLISHED_END_STONE = add("polished_end_stone", new Block(settings()));
        add("polished_end_stone_stairs", new StairsBlock(POLISHED_END_STONE.getDefaultState(), settings()));
        add("polished_end_stone_slab", new SlabBlock(settings()));
        add("polished_end_stone_wall", new WallBlock(settings()));
        Block END_STONE_TILES = add("end_stone_tiles", new Block(settings()));
        add("end_stone_tiles_stairs", new StairsBlock(END_STONE_TILES.getDefaultState(), settings()));
        add("end_stone_tiles_slab", new SlabBlock(settings()));
        add("end_stone_tiles_wall", new WallBlock(settings()));
        Block CHISELED_END_STONE = add("chiseled_end_stone", new Block(settings()));
        Block CRACKED_END_STONE_BRICKS = add("cracked_end_stone_bricks", new Block(settings()));
        Block END_STONE_PILLAR = add("end_stone_pillar", new PillarBlock(settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> ITEMS.forEach(entries::add));
    }
}
