package io.github.horizongit228.megaend;

import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class EnderiteEquipment {
    private EnderiteEquipment() {}
    public static final Item INGOT = new Item(new Item.Settings().fireproof());

    private static final ToolMaterial MATERIAL = new ToolMaterial() {
        public int getDurability() { return 2750; }
        public float getMiningSpeedMultiplier() { return 10.5f; }
        public float getAttackDamage() { return 5.0f; }
        public TagKey<Block> getInverseTag() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
        public int getEnchantability() { return 20; }
        public Ingredient getRepairIngredient() { return Ingredient.ofItems(INGOT); }
    };

    private static Identifier id(String path) { return Identifier.of("mega_end", path); }
    private static Item add(String path, Item item) { return Registry.register(Registries.ITEM, id(path), item); }
    private static Item.Settings tool(float damage, float speed) {
        return new Item.Settings().fireproof()
                .attributeModifiers(MiningToolItem.createAttributeModifiers(MATERIAL, damage, speed));
    }
    private static Item armor(RegistryEntry<ArmorMaterial> material, ArmorItem.Type type, int durability) {
        return new ArmorItem(material, type, new Item.Settings().fireproof().maxDamage(durability));
    }

    public static void register() {
        add("enderite_ingot", INGOT);
        RegistryEntry<ArmorMaterial> armorMaterial = Registry.registerReference(
                Registries.ARMOR_MATERIAL, id("enderite"), new ArmorMaterial(
                        Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 9,
                                ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.BOOTS, 4,
                                ArmorItem.Type.BODY, 9),
                        22, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
                        () -> Ingredient.ofItems(INGOT),
                        List.of(new ArmorMaterial.Layer(id("enderite"))), 4.5f, 0.2f));
        Item sword = add("enderite_sword", new SwordItem(MATERIAL, new Item.Settings().fireproof()
                .attributeModifiers(SwordItem.createAttributeModifiers(MATERIAL, 3, -2.4f))));
        Item pickaxe = add("enderite_pickaxe", new PickaxeItem(MATERIAL, tool(1, -2.8f)));
        Item axe = add("enderite_axe", new AxeItem(MATERIAL, tool(5, -3.0f)));
        Item shovel = add("enderite_shovel", new ShovelItem(MATERIAL, tool(1.5f, -3.0f)));
        Item hoe = add("enderite_hoe", new HoeItem(MATERIAL, tool(-4, 0.0f)));
        Item helmet = add("enderite_helmet", armor(armorMaterial, ArmorItem.Type.HELMET, 495));
        Item chestplate = add("enderite_chestplate", armor(armorMaterial, ArmorItem.Type.CHESTPLATE, 720));
        Item leggings = add("enderite_leggings", armor(armorMaterial, ArmorItem.Type.LEGGINGS, 675));
        Item boots = add("enderite_boots", armor(armorMaterial, ArmorItem.Type.BOOTS, 585));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> e.add(INGOT));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(pickaxe); e.add(axe); e.add(shovel); e.add(hoe);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(sword); e.add(axe); e.add(helmet); e.add(chestplate); e.add(leggings); e.add(boots);
        });
    }
}
