package io.github.horizongit228.megaend.mixin;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.gen.feature.EndSpikeFeature;
import net.minecraft.world.gen.feature.EndSpikeFeatureConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EndSpikeFeature.class)
public abstract class EndSpikeMixin {
    @Inject(method = "generateSpike", at = @At("TAIL"))
    private void megaEnd$decorate(ServerWorldAccess world, Random random, EndSpikeFeatureConfig config,
                                   EndSpikeFeature.Spike spike, CallbackInfo ci) {
        int cx = spike.getCenterX(), cz = spike.getCenterZ(), r = spike.getRadius(), top = spike.getHeight();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int y = Math.max(40, world.getBottomY()); y < top; y++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                int dist = dx*dx + dz*dz;
                if (dist < (r-1)*(r-1)) continue;
                pos.set(cx+dx, y, cz+dz);
                if (!world.getBlockState(pos).isOf(Blocks.OBSIDIAN)) continue;
                boolean surface = false;
                for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                    if (world.getBlockState(pos.offset(dir)).isAir()) { surface = true; break; }
                }
                if (!surface) continue;
                int fromTop = top-y;
                Block material = null;
                if (fromTop <= 2 || fromTop == 6 || y % 16 == 0) material = Blocks.POLISHED_BLACKSTONE_BRICKS;
                else if (fromTop == 3 || y % 16 == 1) material = Blocks.PURPUR_BLOCK;
                else if ((dx == 0 || dz == 0) && y % 5 == 0) material = Blocks.CRYING_OBSIDIAN;
                else if (dx == 0 || dz == 0) material = Blocks.PURPUR_PILLAR;
                if (material != null) world.setBlockState(pos, material.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }
    }
}
