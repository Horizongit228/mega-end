package io.github.horizongit228.megaend;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public final class PrimordialTrophyBlock extends Block {
    public PrimordialTrophyBlock(Settings settings){super(settings);}
    private static final VoxelShape SHAPE=VoxelShapes.union(
        Block.createCuboidShape(2,0,3,14,2,14),
        Block.createCuboidShape(4,2,6,12,4,12),
        Block.createCuboidShape(3,4,5,13,12,13),
        Block.createCuboidShape(4,4,1,12,8,6),
        Block.createCuboidShape(5,3,1,11,4,6),
        Block.createCuboidShape(2,7,5,4,11,10),
        Block.createCuboidShape(12,7,5,14,11,10),
        Block.createCuboidShape(2,11,9,5,14,13),
        Block.createCuboidShape(2,14,10,4,16,13),
        Block.createCuboidShape(11,11,9,14,14,13),
        Block.createCuboidShape(12,14,10,14,16,13),
        Block.createCuboidShape(7,12,7,9,15,10));
    @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return SHAPE;}
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return SHAPE;}
    @Override protected VoxelShape getCullingShape(BlockState state,BlockView world,BlockPos pos){return VoxelShapes.empty();}
}
