package io.github.horizongit228.megaend;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
public final class MegaEndTab {
    public static void register() {
        Registry.register(Registries.ITEM_GROUP, Identifier.of("mega_end", "main"),
            FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.mega_end.main"))
                .icon(() -> new ItemStack(MegaEnd.ENDERITE_CRYSTAL))
                .entries((context, entries) -> {
                    for (String name : new String[] {
                        "end_key", "enderite_ore", "enderite_crystal", "enderite_ingot",
                        "enderite_sword", "enderite_pickaxe", "enderite_axe", "enderite_shovel",
                        "enderite_hoe", "enderite_helmet", "enderite_chestplate", "enderite_leggings",
                        "enderite_boots", "end_log", "end_wood", "stripped_end_log",
                        "stripped_end_wood", "end_planks", "end_leaves", "end_sapling",
                        "end_stairs", "end_slab", "end_fence", "end_fence_gate",
                        "end_door", "end_trapdoor", "end_button", "end_pressure_plate",
                        "end_stick", "end_ladder", "dragon_sigil", "ancient_dragon_heart"
                    }) entries.add(Registries.ITEM.get(Identifier.of("mega_end", name)));
                    EndStoneBuilding.ITEMS.forEach(entries::add);
                    SecretContent.ITEMS.forEach(entries::add);
                    EndWildlife.ITEMS.forEach(entries::add);
                    DragonExpansion.ITEMS.forEach(entries::add);
                }).build());
    }
}
