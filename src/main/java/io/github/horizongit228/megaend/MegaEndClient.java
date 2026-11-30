package io.github.horizongit228.megaend;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.util.Identifier;
public final class MegaEndClient implements ClientModInitializer {
    public void onInitializeClient() {
        DragonFatherRenderer.register();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), EndWood.SAPLING, EndWood.DOOR, EndWood.TRAPDOOR, EndWood.LADDER);
        BlockRenderLayerMap.INSTANCE.putBlock(EndWood.LEAVES, RenderLayer.getCutoutMipped());
        FluidRenderHandlerRegistry.INSTANCE.register(EndFluids.ETHER, EndFluids.FLOWING_ETHER,
                new SimpleFluidRenderHandler(Identifier.of("mega_end", "block/end_ether_still"),
                        Identifier.of("mega_end", "block/end_ether_flow")));
        FluidRenderHandlerRegistry.INSTANCE.register(EndFluids.VOID, EndFluids.FLOWING_VOID,
                new SimpleFluidRenderHandler(Identifier.of("mega_end", "block/void_fluid_still"),
                        Identifier.of("mega_end", "block/void_fluid_flow")));
        BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getTranslucent(), EndFluids.ETHER, EndFluids.FLOWING_ETHER);
        BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getSolid(), EndFluids.VOID, EndFluids.FLOWING_VOID);
    }
}
