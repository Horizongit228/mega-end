package io.github.horizongit228.megaend;
import java.util.Optional;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.gen.feature.ConfiguredFeature;
public final class EndWood {
    private static Identifier id(String path) { return Identifier.of("mega_end", path); }
    private static AbstractBlock.Settings copy(Block block) { return AbstractBlock.Settings.copy(block); }
    private static Block add(String name, Block block) {
        Registry.register(Registries.BLOCK, id(name), block);
        Registry.register(Registries.ITEM, id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }
    public static Block LOG, WOOD, STRIPPED_LOG, STRIPPED_WOOD, PLANKS, LEAVES, SAPLING, DOOR, TRAPDOOR, LADDER;
    public static Item STICK;
    public static void register() {
        LOG = add("end_log", new PillarBlock(copy(Blocks.WARPED_STEM)));
        WOOD = add("end_wood", new PillarBlock(copy(Blocks.WARPED_HYPHAE)));
        STRIPPED_LOG = add("stripped_end_log", new PillarBlock(copy(Blocks.STRIPPED_WARPED_STEM)));
        STRIPPED_WOOD = add("stripped_end_wood", new PillarBlock(copy(Blocks.STRIPPED_WARPED_HYPHAE)));
        PLANKS = add("end_planks", new Block(copy(Blocks.WARPED_PLANKS)));
        LEAVES = add("end_leaves", new LeavesBlock(copy(Blocks.AZALEA_LEAVES)));
        RegistryKey<ConfiguredFeature<?, ?>> tree = RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, id("end_tree"));
        SaplingGenerator generator = new SaplingGenerator("mega_end:end_tree", Optional.empty(), Optional.of(tree), Optional.empty());
        SAPLING = add("end_sapling", new SaplingBlock(generator, copy(Blocks.OAK_SAPLING)) {
            @Override
            protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
                return floor.isOf(Blocks.END_STONE) || super.canPlantOnTop(floor, world, pos);
            }
        });
        add("end_stairs", new StairsBlock(PLANKS.getDefaultState(), copy(Blocks.WARPED_STAIRS)));
        add("end_slab", new SlabBlock(copy(Blocks.WARPED_SLAB)));
        add("end_fence", new FenceBlock(copy(Blocks.WARPED_FENCE)));
        add("end_fence_gate", new FenceGateBlock(WoodType.WARPED, copy(Blocks.WARPED_FENCE_GATE)));
        DOOR = add("end_door", new DoorBlock(BlockSetType.WARPED, copy(Blocks.WARPED_DOOR)));
        TRAPDOOR = add("end_trapdoor", new TrapdoorBlock(BlockSetType.WARPED, copy(Blocks.WARPED_TRAPDOOR)));
        add("end_button", new ButtonBlock(BlockSetType.WARPED, 30, copy(Blocks.WARPED_BUTTON)));
        add("end_pressure_plate", new PressurePlateBlock(BlockSetType.WARPED, copy(Blocks.WARPED_PRESSURE_PLATE)));
        LADDER = add("end_ladder", new LadderBlock(copy(Blocks.LADDER)));
        STICK = Registry.register(Registries.ITEM, id("end_stick"), new Item(new Item.Settings()));
        StrippableBlockRegistry.register(LOG, STRIPPED_LOG);
        StrippableBlockRegistry.register(WOOD, STRIPPED_WOOD);
    }
}
