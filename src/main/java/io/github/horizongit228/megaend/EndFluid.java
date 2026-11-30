package io.github.horizongit228.megaend;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class EndFluid extends FlowableFluid {
    protected final boolean harmful;
    protected EndFluid(boolean harmful) { this.harmful = harmful; }

    @Override public Fluid getStill() { return harmful ? EndFluids.VOID : EndFluids.ETHER; }
    @Override public Fluid getFlowing() { return harmful ? EndFluids.FLOWING_VOID : EndFluids.FLOWING_ETHER; }
    @Override public Item getBucketItem() { return harmful ? EndFluids.VOID_BUCKET : EndFluids.ETHER_BUCKET; }
    @Override public boolean matchesType(Fluid fluid) { return fluid == getStill() || fluid == getFlowing(); }
    @Override protected boolean isInfinite(World world) { return false; }
    @Override public int getMaxFlowDistance(WorldView world) { return harmful ? 2 : 4; }
    @Override public int getLevelDecreasePerBlock(WorldView world) { return harmful ? 2 : 1; }
    @Override public int getTickRate(WorldView world) { return harmful ? 20 : 5; }
    @Override protected float getBlastResistance() { return 100.0f; }
    @Override protected boolean canBeReplacedWith(FluidState state, BlockView world, BlockPos pos, Fluid fluid, Direction direction) {
        return direction == Direction.DOWN && !matchesType(fluid);
    }
    @Override protected void beforeBreakingBlock(WorldAccess world, BlockPos pos, BlockState state) {
        Block.dropStacks(state, world, pos, state.hasBlockEntity() ? world.getBlockEntity(pos) : null);
    }
    @Override public BlockState toBlockState(FluidState state) {
        return (harmful ? EndFluids.VOID_BLOCK : EndFluids.ETHER_BLOCK)
                .getDefaultState().with(FluidBlock.LEVEL, getBlockStateLevel(state));
    }
    @Override public void randomDisplayTick(World world, BlockPos pos, FluidState state, Random random) {
        if (random.nextInt(6) == 0 && world.getBlockState(pos.up()).isAir()) {
            world.addParticle(harmful ? ParticleTypes.DRAGON_BREATH : ParticleTypes.REVERSE_PORTAL,
                    pos.getX()+random.nextDouble(), pos.getY()+state.getHeight()+0.05,
                    pos.getZ()+random.nextDouble(), 0, 0.03, 0);
        }
    }
    public static final class Still extends EndFluid {
        public Still(boolean harmful) { super(harmful); }
        @Override public int getLevel(FluidState state) { return 8; }
        @Override public boolean isStill(FluidState state) { return true; }
    }
    public static final class Flowing extends EndFluid {
        public Flowing(boolean harmful) { super(harmful); }
        @Override protected void appendProperties(StateManager.Builder<Fluid, FluidState> builder) {
            super.appendProperties(builder);
            builder.add(LEVEL);
        }
        @Override public int getLevel(FluidState state) { return state.get(LEVEL); }
        @Override public boolean isStill(FluidState state) { return false; }
    }
}
