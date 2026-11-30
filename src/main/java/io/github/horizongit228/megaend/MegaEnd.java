package io.github.horizongit228.megaend;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

public final class MegaEnd implements ModInitializer {
    public static final String MOD_ID = "mega_end";
    public static final RegistryKey<Biome> LEGACY_CHORUS_FOREST =
            RegistryKey.of(RegistryKeys.BIOME, id("chorus_forest"));
    public static final RegistryKey<Biome> END_FOREST = RegistryKey.of(RegistryKeys.BIOME, id("end_forest"));
    public static final RegistryKey<PlacedFeature> ENDERITE_ORE_FEATURE =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("enderite_ore"));
    public static final Block ENDERITE_ORE = new Block(
            AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f, 9.0f).requiresTool());
    public static final Item ENDERITE_CRYSTAL = new Item(new Item.Settings());

    public static final Item END_KEY = new EndKeyItem(new Item.Settings().maxCount(16));

    private static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.BLOCK, id("enderite_ore"), ENDERITE_ORE);
        Registry.register(Registries.ITEM, id("enderite_ore"),
                new BlockItem(ENDERITE_ORE, new Item.Settings()));
        Registry.register(Registries.ITEM, id("enderite_crystal"), ENDERITE_CRYSTAL);
        Registry.register(Registries.ITEM, id("end_key"), END_KEY);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL)
                .register(entries -> entries.add(ENDERITE_ORE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register(entries -> entries.add(ENDERITE_CRYSTAL));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(END_KEY));

        EnderiteEquipment.register();
        EndWood.register();
        EndStoneBuilding.register();
        EndFluids.register();
        DragonBoss.register();
        SecretContent.register();
        MegaEndTab.register();
        TheEndBiomes.addHighlandsBiome(END_FOREST, 3.0);
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(END_FOREST, BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS),
                GenerationStep.Feature.FLUID_SPRINGS,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("ether_spring")));
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_BARRENS),
                GenerationStep.Feature.FLUID_SPRINGS,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("void_spring")));
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS),
                GenerationStep.Feature.VEGETAL_DECORATION,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("dense_chorus")));
        BiomeModifications.addFeature(
                BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS, BiomeKeys.END_MIDLANDS,
                        BiomeKeys.END_BARRENS, BiomeKeys.SMALL_END_ISLANDS, END_FOREST, LEGACY_CHORUS_FOREST, SecretContent.ASTRAL, SecretContent.ECLIPSE),
                GenerationStep.Feature.UNDERGROUND_ORES, ENDERITE_ORE_FEATURE);
    }
}
