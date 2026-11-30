package io.github.horizongit228.megaend;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class DragonExpansion {
    public static final List<Item> ITEMS=new ArrayList<>();
    public static final RegistryKey<Biome> VOID_DUNES=RegistryKey.of(RegistryKeys.BIOME,id("void_dunes"));
    public static Block ALTAR, SPENT;
    public static BlockEntityType<DragonAltarBlock.AltarEntity> ALTAR_TYPE;
    private static Identifier id(String path){return Identifier.of("mega_end",path);}
    private static AbstractBlock.Settings settings(float hardness,int light){return AbstractBlock.Settings.copy(Blocks.END_STONE).strength(hardness,12).requiresTool().luminance(s->light);}
    private static Item addItem(String name,Item item){Registry.register(Registries.ITEM,id(name),item);ITEMS.add(item);return item;}
    private static Block addBlock(String name,Block block){Registry.register(Registries.BLOCK,id(name),block);addItem(name,new BlockItem(block,new Item.Settings()));return block;}
    private static final ToolMaterial MATERIAL=new ToolMaterial(){
        public int getDurability(){return 3600;}
        public float getMiningSpeedMultiplier(){return 13f;}
        public float getAttackDamage(){return 7f;}
        public TagKey<Block> getInverseTag(){return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;}
        public int getEnchantability(){return 25;}
        public Ingredient getRepairIngredient(){return Ingredient.ofItems(Registries.ITEM.get(id("dragonsteel")));}
    };
    private static Item.Settings tool(float damage,float speed){return new Item.Settings().fireproof().attributeModifiers(MiningToolItem.createAttributeModifiers(MATERIAL,damage,speed));}
    public static void register(){
        Block VOID_BASALT = addBlock("void_basalt",new Block(settings(4,0)));
        Block VOID_BRICKS = addBlock("void_bricks",new Block(settings(4,0)));
        Block VOID_TILES = addBlock("void_tiles",new Block(settings(4,0)));
        Block VOID_PILLAR = addBlock("void_pillar",new PillarBlock(settings(4,0)));
        Block VOID_LANTERN = addBlock("void_lantern",new Block(settings(3,15)));
        Block DRAGONSTONE = addBlock("dragonstone",new Block(settings(5,0)));
        Block DRAGONSTONE_BRICKS = addBlock("dragonstone_bricks",new Block(settings(5,0)));
        Block DRAGONSTONE_TILES = addBlock("dragonstone_tiles",new Block(settings(5,0)));
        Block DRAGONSTONE_PILLAR = addBlock("dragonstone_pillar",new PillarBlock(settings(5,0)));
        Block DRAGONSTONE_LAMP = addBlock("dragonstone_lamp",new Block(settings(4,15)));
        Block ANCIENT_GOLD = addBlock("ancient_gold",new Block(settings(4,0)));
        Block DRAGON_SCALE_BLOCK = addBlock("dragon_scale_block",new Block(settings(4,2)));
        SPENT = addBlock("spent_altar",new Block(settings(6,3)));
        ALTAR = Registry.register(Registries.BLOCK,id("dragon_altar"),new DragonAltarBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).luminance(s -> 15)));
        addBlock("void_bricks_stairs",new StairsBlock(VOID_BRICKS.getDefaultState(),settings(4,0)));
        addBlock("void_bricks_slab",new SlabBlock(settings(4,0)));
        addBlock("void_bricks_wall",new WallBlock(settings(4,0)));
        addBlock("dragonstone_bricks_stairs",new StairsBlock(DRAGONSTONE_BRICKS.getDefaultState(),settings(4,0)));
        addBlock("dragonstone_bricks_slab",new SlabBlock(settings(4,0)));
        addBlock("dragonstone_bricks_wall",new WallBlock(settings(4,0)));
        ALTAR_TYPE=Registry.register(Registries.BLOCK_ENTITY_TYPE,id("dragon_altar"),BlockEntityType.Builder.create(DragonAltarBlock.AltarEntity::new,ALTAR).build(null));
        addItem("dragon_scale",new Item(new Item.Settings().fireproof()));
        addItem("void_fragment",new Item(new Item.Settings().fireproof()));
        addItem("dragonsteel_pickaxe",new PickaxeItem(MATERIAL,tool(1,-2.8f)));
        addItem("dragonsteel_axe",new AxeItem(MATERIAL,tool(5,-3.0f)));
        addItem("dragonsteel_shovel",new ShovelItem(MATERIAL,tool(1.5f,-3.0f)));
        addItem("dragonsteel_hoe",new HoeItem(MATERIAL,tool(-6,0f)));
        addItem("void_charm",new Charm(false));
        addItem("dragon_charm",new Charm(true));
        addItem("dragonfruit",new Item(new Item.Settings().food(new FoodComponent.Builder().nutrition(8).saturationModifier(0.9f).build())));
        TheEndBiomes.addHighlandsBiome(VOID_DUNES,1.3);
    }
    private static final class Charm extends Item {
        private final boolean dragon;
        Charm(boolean dragon){super(new Settings().maxCount(1).fireproof().rarity(Rarity.EPIC));this.dragon=dragon;}
        @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity player,Hand hand){
            ItemStack stack=player.getStackInHand(hand);
            if(player.getItemCooldownManager().isCoolingDown(this))return TypedActionResult.fail(stack);
            if(world instanceof ServerWorld server){
                if(dragon){
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,300,2));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE,300,1));
                }else{
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,600,0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,600,0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,600,1));
                }
                player.getItemCooldownManager().set(this,1200);
                server.spawnParticles(ParticleTypes.REVERSE_PORTAL,player.getX(),player.getY()+1,player.getZ(),40,0.6,0.8,0.6,0.07);
            }
            return TypedActionResult.success(stack,world.isClient);
        }
    }
}
