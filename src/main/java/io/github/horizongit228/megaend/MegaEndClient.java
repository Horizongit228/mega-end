package io.github.horizongit228.megaend;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
public final class MegaEndClient implements ClientModInitializer {
    public void onInitializeClient() {
        DragonFatherRenderer.register();
        EndWildlifeRenderer.register();
        net.fabricmc.fabric.api.object.builder.v1.client.model.FabricModelPredicateProviderRegistry.register(BiomeProgression.SHIELD, Identifier.ofVanilla("blocking"),(stack,world,entity,seed)->entity!=null&&entity.isUsingItem()&&entity.getActiveItem()==stack?1:0);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), EndWood.SAPLING, EndWood.DOOR, EndWood.TRAPDOOR, EndWood.LADDER);
        BlockRenderLayerMap.INSTANCE.putBlock(EndWood.LEAVES, RenderLayer.getCutoutMipped());
    }
}
