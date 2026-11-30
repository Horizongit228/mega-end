package io.github.horizongit228.megaend;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class DragonBoss {
    public static EntityType<DragonFatherEntity> FATHER;
    public static Item SIGIL, HEART;
    private static Identifier id(String path) { return Identifier.of("mega_end", path); }
    public static void register() {
        FATHER = Registry.register(Registries.ENTITY_TYPE, id("dragon_father"),
            EntityType.Builder.create(DragonFatherEntity::new, SpawnGroup.MONSTER)
                .dimensions(4.5f, 3.0f).maxTrackingRange(12).trackingTickInterval(2).makeFireImmune()
                .build("mega_end:dragon_father"));
        FabricDefaultAttributeRegistry.register(FATHER, DragonFatherEntity.createAttributes());
        SIGIL = Registry.register(Registries.ITEM, id("dragon_sigil"), new DragonSigilItem(new Item.Settings().maxCount(1)));
        HEART = Registry.register(Registries.ITEM, id("ancient_dragon_heart"), new Item(new Item.Settings().maxCount(16).fireproof()));
    }
}
