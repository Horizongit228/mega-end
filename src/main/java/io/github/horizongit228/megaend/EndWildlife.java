package io.github.horizongit228.megaend;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public final class EndWildlife {
    public static final List<Item> ITEMS = new ArrayList<>();
    public static EntityType<EndMob> CRAWLER, SENTINEL, STALKER;
    public static Item BOW;
    private static Identifier id(String path) { return Identifier.of("mega_end",path); }
    private static Item item(String name, Item item) {
        Registry.register(Registries.ITEM,id(name),item); ITEMS.add(item); return item;
    }
    private static EntityType<EndMob> mob(String name,float width,float height,double hp,double attack,double speed,double armor,int primary,int secondary) {
        EntityType<EndMob> type=Registry.register(Registries.ENTITY_TYPE,id(name),
            FabricEntityTypeBuilder.<EndMob>createMob()
                .spawnGroup(SpawnGroup.MONSTER).entityFactory(EndMob::new)
                .dimensions(EntityDimensions.fixed(width,height))
                .spawnRestriction(SpawnLocationTypes.ON_GROUND,Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,HostileEntity::canSpawnIgnoreLightLevel)
                .build());
        FabricDefaultAttributeRegistry.register(type,HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH,hp).add(EntityAttributes.GENERIC_ATTACK_DAMAGE,attack)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED,speed).add(EntityAttributes.GENERIC_ARMOR,armor)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE,24));
        item(name+"_spawn_egg",new SpawnEggItem(type,primary,secondary,new Item.Settings()));
        return type;
    }
    public static void register() {
        CRAWLER=mob("chorus_crawler",1.15f,0.7f,18,4,0.34,2,0x593a6e,0xcbaa77);
        SENTINEL=mob("crystal_sentinel",1.0f,2.4f,40,8,0.22,8,0x48536d,0x71ddec);
        STALKER=mob("void_stalker",0.85f,1.9f,26,6,0.30,3,0x23182e,0xdc609f);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(MegaEnd.END_FOREST,BiomeKeys.END_HIGHLANDS),SpawnGroup.MONSTER,CRAWLER,14,2,4);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(SecretContent.ASTRAL,BiomeKeys.END_MIDLANDS),SpawnGroup.MONSTER,SENTINEL,9,1,2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(SecretContent.ECLIPSE,DragonExpansion.VOID_DUNES,BiomeKeys.END_HIGHLANDS),SpawnGroup.MONSTER,STALKER,10,1,2);
        Block shelf=Registry.register(Registries.BLOCK,id("end_bookshelf"),new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF)));
        item("end_bookshelf",new BlockItem(shelf,new Item.Settings()));
        BOW=item("enderite_bow",new EnderiteBow(new Item.Settings().maxDamage(1536).fireproof()));
    }
}
