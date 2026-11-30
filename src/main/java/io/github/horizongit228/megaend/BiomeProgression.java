package io.github.horizongit228.megaend;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
public final class BiomeProgression {
    public static Item SHIELD;
    private static Identifier id(String path){return Identifier.of("mega_end",path);}
    private static void addResource(String name,String ore){
        Registry.register(Registries.ITEM,id(name),new Item(new Item.Settings().fireproof()));
        Block block=Registry.register(Registries.BLOCK,id(ore),new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.5f,9f).requiresTool()));
        Registry.register(Registries.ITEM,id(ore),new BlockItem(block,new Item.Settings()));
    }
    public static void register(){
        addResource("forest_resin","resin_deposit");
        addResource("astral_dust","astral_geode");
        addResource("eclipse_ember","eclipse_geode");
        addResource("void_essence","void_geode");
        addResource("chorus_gem","chorus_geode");
        addResource("deep_pearl","pearl_ore");
        addResource("edge_shard","edge_ore");
        addResource("wind_crystal","wind_ore");
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(MegaEnd.END_FOREST, MegaEnd.LEGACY_CHORUS_FOREST),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("resin_deposit")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(SecretContent.ASTRAL),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("astral_geode")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(SecretContent.ECLIPSE),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("eclipse_geode")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(DragonExpansion.VOID_DUNES),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("void_geode")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("chorus_geode")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BiomeKeys.END_MIDLANDS),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("pearl_ore")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BiomeKeys.END_BARRENS),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("edge_ore")));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(BiomeKeys.SMALL_END_ISLANDS),GenerationStep.Feature.UNDERGROUND_ORES,RegistryKey.of(RegistryKeys.PLACED_FEATURE,id("wind_ore")));
        SHIELD=Registry.register(Registries.ITEM,id("end_shield"),new ShieldItem(new Item.Settings().maxDamage(1800).fireproof()){
            @Override public boolean canRepair(ItemStack stack,ItemStack ingredient){return ingredient.isOf(EnderiteEquipment.INGOT)||super.canRepair(stack,ingredient);}
        });
    }
}
