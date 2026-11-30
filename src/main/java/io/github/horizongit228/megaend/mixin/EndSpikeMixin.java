package io.github.horizongit228.megaend.mixin;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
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
        Block smooth = Registries.BLOCK.get(Identifier.of("mega_end", "polished_end_stone"));
        Block pillar = Registries.BLOCK.get(Identifier.of("mega_end", "end_stone_pillar"));
        Block carved = Registries.BLOCK.get(Identifier.of("mega_end", "chiseled_end_stone"));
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
                boolean rib = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
                int band = fromTop % 18;
                if (fromTop <= 2) material = smooth;
                else if (fromTop == 3 || fromTop == 7) material = carved;
                else if (fromTop <= 6) material = Blocks.CRYING_OBSIDIAN;
                else if (band == 0 || band == 3) material = smooth;
                else if (band == 1 || band == 2) material = rib ? carved : Blocks.CRYING_OBSIDIAN;
                else if (rib && band == 9) material = Blocks.CRYING_OBSIDIAN;
                else if (rib) material = pillar;
                else if (Math.abs(dx) == Math.abs(dz) && band >= 7 && band <= 11) material = Blocks.CRYING_OBSIDIAN;
                if (material != null) world.setBlockState(pos, material.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }
    }
}
