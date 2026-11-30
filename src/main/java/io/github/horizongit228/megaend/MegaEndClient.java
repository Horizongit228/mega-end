package io.github.horizongit228.megaend;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
public final class MegaEndClient implements ClientModInitializer {
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), EndWood.SAPLING, EndWood.DOOR, EndWood.TRAPDOOR);
        BlockRenderLayerMap.INSTANCE.putBlock(EndWood.LEAVES, RenderLayer.getCutoutMipped());
    }
}
