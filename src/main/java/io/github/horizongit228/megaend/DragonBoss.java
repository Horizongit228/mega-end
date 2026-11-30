package io.github.horizongit228.megaend;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class DragonBoss {
    public static EntityType<DragonFatherEntity> FATHER, PRIMORDIAL;
    public static Item SIGIL, HEART, PRIMORDIAL_SIGIL, PRIMORDIAL_CORE;
    private static Identifier id(String path) { return Identifier.of("mega_end", path); }
    public static void register() {
        FATHER = Registry.register(Registries.ENTITY_TYPE, id("dragon_father"),
            EntityType.Builder.create(DragonFatherEntity::new, SpawnGroup.MONSTER)
                .dimensions(5.2f, 3.8f).maxTrackingRange(12).trackingTickInterval(2).makeFireImmune()
                .build("mega_end:dragon_father"));
        FabricDefaultAttributeRegistry.register(FATHER, DragonFatherEntity.createAttributes());
        PRIMORDIAL = Registry.register(Registries.ENTITY_TYPE,id("primordial_dragon"),
            EntityType.Builder.create(DragonFatherEntity::new,SpawnGroup.MONSTER)
                .dimensions(7.0f,5.0f).maxTrackingRange(16).trackingTickInterval(2).makeFireImmune()
                .build("mega_end:primordial_dragon"));
        FabricDefaultAttributeRegistry.register(PRIMORDIAL,DragonFatherEntity.createAttributes()
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH,1000)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR,16)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR_TOUGHNESS,6));
        PRIMORDIAL_SIGIL=Registry.register(Registries.ITEM,id("primordial_sigil"),new DragonSigilItem(new Item.Settings().maxCount(1).fireproof(),true));
        PRIMORDIAL_CORE=Registry.register(Registries.ITEM,id("primordial_core"),new Item(new Item.Settings().maxCount(16).fireproof()));
        SIGIL = Registry.register(Registries.ITEM, id("dragon_sigil"), new DragonSigilItem(new Item.Settings().maxCount(1)));
        HEART = Registry.register(Registries.ITEM, id("ancient_dragon_heart"), new Item(new Item.Settings().maxCount(16).fireproof()));
    }
}
