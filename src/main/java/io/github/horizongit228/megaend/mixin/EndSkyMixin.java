package io.github.horizongit228.megaend.mixin;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class EndSkyMixin {
    @Unique private static final Identifier MEGA_END_SKY=Identifier.of("mega_end","textures/environment/end_panorama.png");
    @Unique private static final int SKY_LON=64,SKY_LAT=32;
    @Unique private static final float[][] SKY_VERTICES=megaEnd$createSphere();

    @Unique private static float[][] megaEnd$createSphere(){
        float[][] vertices=new float[(SKY_LON+1)*(SKY_LAT+1)][3];
        for(int y=0;y<=SKY_LAT;y++)for(int x=0;x<=SKY_LON;x++){
            double phi=Math.PI*y/SKY_LAT,theta=2*Math.PI*x/SKY_LON;
            vertices[y*(SKY_LON+1)+x]=new float[]{(float)(100*Math.sin(phi)*Math.cos(theta)),(float)(100*Math.cos(phi)),(float)(100*Math.sin(phi)*Math.sin(theta))};
        }
        return vertices;
    }
    @Inject(method="renderEndSky",at=@At("HEAD"),cancellable=true)
    private void megaEnd$renderSky(MatrixStack matrices,CallbackInfo ci){
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f,1f,1f,1f);
        try{
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0,MEGA_END_SKY);
            Matrix4f matrix=matrices.peek().getPositionMatrix();
            BufferBuilder buffer=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
            for(int y=0;y<SKY_LAT;y++)for(int x=0;x<SKY_LON;x++){
                megaEnd$vertex(buffer,matrix,x,y);
                megaEnd$vertex(buffer,matrix,x,y+1);
                megaEnd$vertex(buffer,matrix,x+1,y+1);
                megaEnd$vertex(buffer,matrix,x+1,y);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }finally{
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
        ci.cancel();
    }
    @Unique private static void megaEnd$vertex(BufferBuilder buffer,Matrix4f matrix,int x,int y){
        float[] pos=SKY_VERTICES[y*(SKY_LON+1)+x];
        buffer.vertex(matrix,pos[0],pos[1],pos[2]).texture((float)x/SKY_LON,(float)y/SKY_LAT).color(255,255,255,255);
    }
}
