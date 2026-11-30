package io.github.horizongit228.megaend;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class EndFluids {
    public static FlowableFluid ETHER, FLOWING_ETHER, VOID, FLOWING_VOID;
    public static Block ETHER_BLOCK, VOID_BLOCK;
    public static Item ETHER_BUCKET, VOID_BUCKET;

    private static Identifier id(String path) { return Identifier.of("mega_end", path); }
    private static FlowableFluid fluid(String name, FlowableFluid fluid) {
        return Registry.register(Registries.FLUID, id(name), fluid);
    }

    public static void register() {
        ETHER = fluid("end_ether", new EndFluid.Still(false));
        FLOWING_ETHER = fluid("flowing_end_ether", new EndFluid.Flowing(false));
        VOID = fluid("void_fluid", new EndFluid.Still(true));
        FLOWING_VOID = fluid("flowing_void_fluid", new EndFluid.Flowing(true));

        ETHER_BLOCK = Registry.register(Registries.BLOCK, id("end_ether"),
                new LiquidBlock(ETHER, false, AbstractBlock.Settings.copy(Blocks.WATER).luminance(s -> 5)));
        VOID_BLOCK = Registry.register(Registries.BLOCK, id("void_fluid"),
                new LiquidBlock(VOID, true, AbstractBlock.Settings.copy(Blocks.LAVA).luminance(s -> 15)));
        ETHER_BUCKET = Registry.register(Registries.ITEM, id("end_ether_bucket"),
                new BucketItem(ETHER, new Item.Settings().maxCount(1)));
        VOID_BUCKET = Registry.register(Registries.ITEM, id("void_fluid_bucket"),
                new BucketItem(VOID, new Item.Settings().maxCount(1).recipeRemainder(Items.BUCKET)));
    }

    private static final class LiquidBlock extends FluidBlock {
        private final boolean harmful;
        LiquidBlock(FlowableFluid fluid, boolean harmful, Settings settings) {
            super(fluid, settings);
            this.harmful = harmful;
        }
        @Override
        protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            super.onEntityCollision(state, world, pos, entity);
            if (harmful && !world.isClient && entity instanceof LivingEntity living) {
                // Vanilla damage cooldown prevents repeated hits from adjacent fluid blocks.
                // Magic damage is not prevented by Fire Resistance.
                living.damage(world.getDamageSources().magic(), 10.0f);
            }
        }
    }
}
