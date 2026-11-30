package io.github.horizongit228.megaend;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.block.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class SecretContent {
    public static final List<Item> ITEMS = new ArrayList<>();
    public static final RegistryKey<Biome> ASTRAL = RegistryKey.of(RegistryKeys.BIOME,id("astral_fields"));
    public static final RegistryKey<Biome> ECLIPSE = RegistryKey.of(RegistryKeys.BIOME,id("eclipse_wastes"));
    private static Identifier id(String path) { return Identifier.of("mega_end",path); }
    private static Block addBlock(String name, Block block) {
        Registry.register(Registries.BLOCK,id(name),block);
        addItem(name,new BlockItem(block,new Item.Settings()));
        return block;
    }
    private static Item addItem(String name, Item item) {
        Registry.register(Registries.ITEM,id(name),item); ITEMS.add(item); return item;
    }
    public static void register() {
        Block ASTRAL_STONE = addBlock("astral_stone", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ASTRAL_BRICKS = addBlock("astral_bricks", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ASTRAL_TILES = addBlock("astral_tiles", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ASTRAL_PILLAR = addBlock("astral_pillar", new PillarBlock(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block AZURE_CRYSTAL = addBlock("azure_crystal", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(2.0f,9.0f).requiresTool().luminance(s -> 10)));
        Block AZURE_LAMP = addBlock("azure_lamp", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(2.0f,9.0f).requiresTool().luminance(s -> 15)));
        Block AZURE_MOSAIC = addBlock("azure_mosaic", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 3)));
        Block ECLIPSE_STONE = addBlock("eclipse_stone", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ECLIPSE_BRICKS = addBlock("eclipse_bricks", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ECLIPSE_TILES = addBlock("eclipse_tiles", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block ECLIPSE_PILLAR = addBlock("eclipse_pillar", new PillarBlock(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4.0f,9.0f).requiresTool().luminance(s -> 0)));
        Block CRIMSON_CRYSTAL = addBlock("crimson_crystal", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 8)));
        Block CRIMSON_LAMP = addBlock("crimson_lamp", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(2.0f,9.0f).requiresTool().luminance(s -> 15)));
        Block CRIMSON_MOSAIC = addBlock("crimson_mosaic", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(3.0f,9.0f).requiresTool().luminance(s -> 3)));
        Block ANCIENT_SEAL = addBlock("ancient_seal", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4.0f,9.0f).requiresTool().luminance(s -> 6)));
        Block HEARTSTONE = addBlock("heartstone", new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(5.0f,9.0f).requiresTool().luminance(s -> 12)));
        addBlock("astral_bricks_stairs", new StairsBlock(ASTRAL_BRICKS.getDefaultState(), AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        addBlock("astral_bricks_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        addBlock("astral_bricks_wall", new WallBlock(AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        addBlock("eclipse_bricks_stairs", new StairsBlock(ECLIPSE_BRICKS.getDefaultState(), AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        addBlock("eclipse_bricks_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        addBlock("eclipse_bricks_wall", new WallBlock(AbstractBlock.Settings.copy(Blocks.END_STONE_BRICK_STAIRS)));
        for(String name : new String[]{"azure_shard","crimson_shard","forgotten_fragment","dragonsteel"})
            addItem(name,new Item(new Item.Settings().fireproof()));
        addItem("ward_relic",new Relic(0));
        addItem("wind_relic",new Relic(1));
        addItem("fury_relic",new Relic(2));
        addItem("dragonsteel_sword",new SwordItem(EnderiteEquipment.MATERIAL,
            new Item.Settings().fireproof().rarity(Rarity.EPIC)
                .attributeModifiers(SwordItem.createAttributeModifiers(EnderiteEquipment.MATERIAL,8,-2.4f))));
        TheEndBiomes.addHighlandsBiome(ASTRAL,1.5);
        TheEndBiomes.addHighlandsBiome(ECLIPSE,1.2);
    }
    private static final class Relic extends Item {
        private final int kind;
        Relic(int kind) { super(new Settings().maxCount(1).fireproof().rarity(Rarity.EPIC)); this.kind=kind; }
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
            ItemStack stack=player.getStackInHand(hand);
            if(player.getItemCooldownManager().isCoolingDown(this)) return TypedActionResult.fail(stack);
            if(world instanceof ServerWorld server) {
                if(kind==0) {
                    player.heal(8);
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE,200,1));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION,120,1));
                } else if(kind==1) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,400,0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,400,1));
                } else {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,240,2));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE,240,0));
                }
                player.getItemCooldownManager().set(this,kind==0?1200:900);
                server.spawnParticles(ParticleTypes.REVERSE_PORTAL,player.getX(),player.getY()+1,player.getZ(),40,0.6,0.8,0.6,0.1);
            }
            return TypedActionResult.success(stack,world.isClient);
        }
    }
}
