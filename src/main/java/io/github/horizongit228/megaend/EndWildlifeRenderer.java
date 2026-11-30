package io.github.horizongit228.megaend;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.object.builder.v1.client.model.FabricModelPredicateProviderRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class EndWildlifeRenderer extends MobEntityRenderer<EndMob,EndWildlifeRenderer.Model> {
    private static final String[] NAMES={"chorus_crawler","crystal_sentinel","void_stalker"};
    private static final EntityModelLayer[] LAYERS=new EntityModelLayer[3];
    public static void register(){
        for(int i=0;i<3;i++){final int k=i;LAYERS[i]=new EntityModelLayer(Identifier.of("mega_end",NAMES[i]),"main");
            EntityModelLayerRegistry.registerModelLayer(LAYERS[i],()->Model.data(k));}
        EntityRendererRegistry.register(EndWildlife.CRAWLER,c->new EndWildlifeRenderer(c,0));
        EntityRendererRegistry.register(EndWildlife.SENTINEL,c->new EndWildlifeRenderer(c,1));
        EntityRendererRegistry.register(EndWildlife.STALKER,c->new EndWildlifeRenderer(c,2));
        FabricModelPredicateProviderRegistry.register(EndWildlife.BOW,Identifier.ofVanilla("pull"),(stack,world,entity,seed)->
            entity!=null&&entity.getActiveItem()==stack?(stack.getMaxUseTime(entity)-entity.getItemUseTimeLeft())/20.0f:0);
        FabricModelPredicateProviderRegistry.register(EndWildlife.BOW,Identifier.ofVanilla("pulling"),(stack,world,entity,seed)->
            entity!=null&&entity.isUsingItem()&&entity.getActiveItem()==stack?1:0);
    }
    private final Identifier texture;
    private EndWildlifeRenderer(EntityRendererFactory.Context context,int variant){
        super(context,new Model(context.getPart(LAYERS[variant]),variant),variant==0?0.5f:0.6f);
        texture=Identifier.of("mega_end","textures/entity/"+NAMES[variant]+".png");
    }
    @Override public Identifier getTexture(EndMob e){return texture;}
    public static final class Model extends SinglePartEntityModel<EndMob>{
        private final ModelPart root,head;
        private final int variant;
        Model(ModelPart root,int variant){this.root=root;this.variant=variant;head=root.getChild("head");}
        static TexturedModelData data(int k){
            ModelData data=new ModelData();ModelPartData root=data.getRoot();
            if(k==0){
                root.addChild("body",ModelPartBuilder.create().uv(0,0).cuboid(-7,-5,-9,14,8,18).uv(0,28).cuboid(-6,-8,-7,12,4,15),ModelTransform.pivot(0,17,0));
                root.addChild("head",ModelPartBuilder.create().uv(60,0).cuboid(-5,-4,-7,10,7,8).uv(60,20).cuboid(-5,-7,-5,2,4,2).uv(60,20).cuboid(3,-7,-5,2,4,2),ModelTransform.pivot(0,18,-8));
                for(int s:new int[]{-1,1})for(int i=0;i<3;i++){
                    root.addChild("leg_"+s+"_"+i,ModelPartBuilder.create().uv(0,52).cuboid(s>0?0:-7,-1,-1,7,2,2).uv(20,52).cuboid(s>0?5:-7,0,-1,2,6,2),ModelTransform.pivot(s*6,18,-6+i*6));
                }
            }else{
                int h=k==1?17:14,w=k==1?12:8;
                root.addChild("body",ModelPartBuilder.create().uv(0,0).cuboid(-w/2,-h, -4,w,h,8).uv(0,35).cuboid(-3,-h-4,-3,6,5,6),ModelTransform.pivot(0,7,0));
                root.addChild("head",ModelPartBuilder.create().uv(55,0).cuboid(-5,-8,-5,10,8,10)
                    .uv(55,22).cuboid(-5,-12,-2,3,5,4).uv(55,22).cuboid(2,-12,-2,3,5,4),ModelTransform.pivot(0,7-h,0));
                for(int s:new int[]{-1,1}){
                    root.addChild("arm_"+s,ModelPartBuilder.create().uv(0,54).cuboid(-3,-2,-3,6,k==1?16:13,6),ModelTransform.pivot(s*(w/2+3),10-h,0));
                    root.addChild("leg_"+s,ModelPartBuilder.create().uv(30,54).cuboid(-3,0,-3,6,17,6),ModelTransform.pivot(s*3,7,0));
                }
            }
            return TexturedModelData.of(data,128,128);
        }
        @Override public ModelPart getPart(){return root;}
        @Override public void setAngles(EndMob entity,float limbAngle,float limbDistance,float age,float headYaw,float headPitch){
            head.yaw=headYaw*0.0174533f;head.pitch=headPitch*0.0174533f;
            if(variant==0){
                for(int s:new int[]{-1,1})for(int i=0;i<3;i++){
                    ModelPart leg=root.getChild("leg_"+s+"_"+i);
                    leg.yaw=s*(i-1)*0.20f+MathHelper.cos(limbAngle*1.2f+i*2+s)*0.45f*limbDistance;
                    leg.roll=s*MathHelper.sin(limbAngle*1.2f+i*2+s)*0.30f*limbDistance;
                }
            }else for(int s:new int[]{-1,1}){
                root.getChild("leg_"+s).pitch=MathHelper.cos(limbAngle*0.6662f+(s==1?0:3.14159f))*0.9f*limbDistance;
                root.getChild("arm_"+s).pitch=entity.isAttacking()?-1.4f+MathHelper.sin(age*0.3f)*0.18f:-root.getChild("leg_"+s).pitch*0.75f;
            }
        }
    }
}
