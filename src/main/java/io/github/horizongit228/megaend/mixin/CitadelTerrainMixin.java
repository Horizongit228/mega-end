package io.github.horizongit228.megaend.mixin;

import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.JigsawStructure;
import net.minecraft.world.gen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(JigsawStructure.class)
public abstract class CitadelTerrainMixin {
    @Shadow @Final private Optional<Identifier> startJigsawName;

    @Inject(method = "getStructurePosition", at = @At("HEAD"), cancellable = true)
    private void megaEnd$requireIsland(Structure.Context context,
            CallbackInfoReturnable<Optional<Structure.StructurePosition>> cir) {
        if (!startJigsawName.filter(Identifier.of("mega_end", "citadel_anchor")::equals).isPresent()) return;
        int x = context.chunkPos().getStartX(), z = context.chunkPos().getStartZ();
        int center = height(context, x, z);
        if (center < 40) { cir.setReturnValue(Optional.empty()); return; }
        // The centered template is 41x41. Include a four-block buffer
        // and reject steep ground and void before the structure start is accepted.
        for (int dx = -24; dx <= 24; dx += 6) {
            for (int dz = -24; dz <= 24; dz += 6) {
                int h = height(context, x + dx, z + dz);
                if (h < 40 || h < center - 3 || h > center + 5) {
                    cir.setReturnValue(Optional.empty());
                    return;
                }
            }
        }
    }

    private static int height(Structure.Context context, int x, int z) {
        return context.chunkGenerator().getHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG,
                context.world(), context.noiseConfig());
    }
}
