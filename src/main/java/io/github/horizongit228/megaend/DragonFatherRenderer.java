package io.github.horizongit228.megaend;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class DragonFatherRenderer extends MobEntityRenderer<DragonFatherEntity, DragonFatherRenderer.DragonModel> {
    private static final Identifier TEXTURE=Identifier.of("mega_end","textures/entity/dragon_father.png");
    private static final EntityModelLayer LAYER=new EntityModelLayer(Identifier.of("mega_end","dragon_father"),"main");
    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER,DragonModel::data);
        EntityRendererRegistry.register(DragonBoss.FATHER,DragonFatherRenderer::new);
    }
    public DragonFatherRenderer(EntityRendererFactory.Context context) {
        super(context,new DragonModel(context.getPart(LAYER)),2.0f);
    }
    @Override public Identifier getTexture(DragonFatherEntity entity) { return TEXTURE; }
    @Override protected void scale(DragonFatherEntity entity,MatrixStack matrices,float tickDelta) { matrices.scale(1.7f,1.7f,1.7f); }

    public static final class DragonModel extends SinglePartEntityModel<DragonFatherEntity> {
        private final ModelPart root, left, right, head, tail, jaw;
        public DragonModel(ModelPart root) {
            this.root=root; left=root.getChild("left_wing");right=root.getChild("right_wing");
            head=root.getChild("head");tail=root.getChild("tail");jaw=head.getChild("jaw");
        }
        public static TexturedModelData data() {
            ModelData data=new ModelData();ModelPartData root=data.getRoot();
            root.addChild("body",ModelPartBuilder.create().uv(0,0).cuboid(-10,-8,-14,20,16,30)
                .uv(108,0).cuboid(-3,-13,-10,6,5,21),ModelTransform.pivot(0,4,0));
            ModelPartData head=root.addChild("head",ModelPartBuilder.create()
                .uv(0,55).cuboid(-7,-6,-12,14,12,14)
                .uv(60,55).cuboid(-6,-1,-20,12,6,9)
                .uv(160,0).cuboid(-7,-12,-2,3,7,5)
                .uv(160,0).cuboid(4,-12,-2,3,7,5)
                .uv(192,0).cuboid(-7,-3,-12,3,2,1)
                .uv(192,0).cuboid(4,-3,-12,3,2,1),
                ModelTransform.pivot(0,0,-13));
            head.addChild("jaw",ModelPartBuilder.create().uv(105,55).cuboid(-6,0,-14,12,3,14),ModelTransform.pivot(0,5,-5));
            root.addChild("left_wing",ModelPartBuilder.create()
                .uv(0,95).cuboid(0,-1,-5,30,3,4)
                .uv(0,110).cuboid(1,1,-1,29,1,20)
                .uv(0,140).cuboid(29,-1,-2,16,3,3)
                .uv(0,155).cuboid(30,1,1,15,1,14),ModelTransform.pivot(9,-2,-7));
            root.addChild("right_wing",ModelPartBuilder.create().mirrored()
                .uv(0,95).cuboid(-30,-1,-5,30,3,4)
                .uv(0,110).cuboid(-30,1,-1,29,1,20)
                .uv(0,140).cuboid(-45,-1,-2,16,3,3)
                .uv(0,155).cuboid(-45,1,1,15,1,14),ModelTransform.pivot(-9,-2,-7));
            ModelPartData tail=root.addChild("tail",ModelPartBuilder.create().uv(110,100).cuboid(-5,-4,0,10,8,22),ModelTransform.pivot(0,4,15));
            tail.addChild("tail_tip",ModelPartBuilder.create().uv(110,140).cuboid(-3,-3,0,6,6,18).uv(160,0).cuboid(-2,-6,9,4,3,6),ModelTransform.pivot(0,0,21));
            for(int x : new int[]{-7,7}) for(int z : new int[]{-9,11}) {
                root.addChild("leg_"+x+"_"+z,ModelPartBuilder.create().uv(180,55).cuboid(-3,0,-3,6,10,6)
                    .uv(180,80).cuboid(-4,8,-7,8,4,10),ModelTransform.pivot(x,10,z));
            }
            return TexturedModelData.of(data,256,256);
        }
        @Override public ModelPart getPart(){return root;}
        @Override public void setAngles(DragonFatherEntity entity,float limbAngle,float limbDistance,float animationProgress,float headYaw,float headPitch) {
            float flap=MathHelper.cos(animationProgress*(entity.getHealth()<300?0.36f:0.23f))*0.48f;
            left.roll=flap;right.roll=-flap;
            tail.yaw=MathHelper.sin(animationProgress*0.12f)*0.20f;
            head.pitch=MathHelper.sin(animationProgress*0.09f)*0.06f;
            jaw.pitch=0.12f+MathHelper.sin(animationProgress*0.16f)*0.12f;
        }
    }
}
