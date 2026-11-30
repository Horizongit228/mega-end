package io.github.horizongit228.megaend;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class DragonFatherRenderer extends MobEntityRenderer<DragonFatherEntity, DragonFatherRenderer.DragonModel> {
    private static final Identifier TEXTURE=Identifier.of("mega_end","textures/entity/dragon_father.png");
    private static final Identifier RAGE=Identifier.of("mega_end","textures/entity/dragon_father_rage.png");
    private static final Identifier PRIMAL=Identifier.of("mega_end","textures/entity/primordial_dragon.png");
    private static final Identifier PRIMAL_AWAKENED=Identifier.of("mega_end","textures/entity/primordial_dragon_awakened.png");
    private static final Identifier PRIMAL_RAGE=Identifier.of("mega_end","textures/entity/primordial_dragon_rage.png");
    private static final EntityModelLayer PRIMAL_LAYER=new EntityModelLayer(Identifier.of("mega_end","primordial_dragon"),"main");
    private static final EntityModelLayer LAYER=new EntityModelLayer(Identifier.of("mega_end","dragon_father"),"main");
    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER,()->DragonModel.data(false));
        EntityModelLayerRegistry.registerModelLayer(PRIMAL_LAYER,()->DragonModel.data(true));
        EntityRendererRegistry.register(DragonBoss.FATHER,c->new DragonFatherRenderer(c,false));
        EntityRendererRegistry.register(DragonBoss.PRIMORDIAL,c->new DragonFatherRenderer(c,true));
    }
    public DragonFatherRenderer(EntityRendererFactory.Context context,boolean primordial) {
        super(context,new DragonModel(context.getPart(primordial?PRIMAL_LAYER:LAYER)),primordial?3.0f:2.0f);
        if(primordial)addFeature(new PrimordialGlow(this));
    }
    @Override public Identifier getTexture(DragonFatherEntity entity) { return entity.isPrimordial()?(entity.getHealth()<=entity.getMaxHealth()/3?PRIMAL_RAGE:entity.getHealth()<=entity.getMaxHealth()*2/3?PRIMAL_AWAKENED:PRIMAL):entity.getHealth()<=300 ? RAGE : TEXTURE; }
    @Override protected void scale(DragonFatherEntity entity,MatrixStack matrices,float tickDelta) { float scale=entity.isPrimordial()?2.40f:1.65f;matrices.scale(scale,scale,scale); }

    private static final class PrimordialGlow extends FeatureRenderer<DragonFatherEntity,DragonModel>{
        private static final RenderLayer[] LAYERS={
            RenderLayer.getEyes(Identifier.of("mega_end","textures/entity/primordial_glow.png")),
            RenderLayer.getEyes(Identifier.of("mega_end","textures/entity/primordial_glow_awakened.png")),
            RenderLayer.getEyes(Identifier.of("mega_end","textures/entity/primordial_glow_rage.png"))};
        PrimordialGlow(FeatureRendererContext<DragonFatherEntity,DragonModel> context){super(context);}
        @Override public void render(MatrixStack matrices,VertexConsumerProvider vertices,int light,DragonFatherEntity entity,
            float limbAngle,float limbDistance,float tickDelta,float animationProgress,float headYaw,float headPitch){
            if(entity.isInvisible())return;
            int phase=entity.getHealth()<=entity.getMaxHealth()/3?2:entity.getHealth()<=entity.getMaxHealth()*2/3?1:0;
            getContextModel().render(matrices,vertices.getBuffer(LAYERS[phase]),LightmapTextureManager.MAX_LIGHT_COORDINATE,OverlayTexture.DEFAULT_UV);
        }
    }

    public static final class DragonModel extends SinglePartEntityModel<DragonFatherEntity> {
        private final ModelPart root, left, right, leftTip, rightTip, neck, head, tail, tailMid, tailTip, jaw, neckBase, tailEnd;
        private float diveBlend,chargeBlend,pulseBlend;
        public DragonModel(ModelPart root) {
            this.root=root; left=root.getChild("left_wing");right=root.getChild("right_wing");
            leftTip=left.getChild("tip");rightTip=right.getChild("tip");
            neckBase=root.getChild("neck_base");neck=neckBase.getChild("neck");head=neck.getChild("head");jaw=head.getChild("jaw");
            tail=root.getChild("tail");tailMid=tail.getChild("mid");tailTip=tailMid.getChild("tip");tailEnd=tailTip.getChild("end");
        }
        public static TexturedModelData data(boolean primordial) {
            ModelData data=new ModelData();ModelPartData root=data.getRoot();
            root.addChild("body",ModelPartBuilder.create()
                .uv(0,0).cuboid(-10,-8,-14,20,16,30)
                .uv(0,64).cuboid(-7,1,-12,14,9,24)
                .uv(100,0).cuboid(-6,-9,-12,12,3,22)
                .uv(170,0).cuboid(-3,-13,-10,6,5,21)
                .uv(250,0).cuboid(-2,-17,-8,4,8,7)
                .uv(250,0).cuboid(-2,-15,2,4,8,7),ModelTransform.pivot(0,3,0));
            ModelPartData neckBase=root.addChild("neck_base",ModelPartBuilder.create().uv(320,0).cuboid(-7,-6,-10,14,13,12).uv(380,0).cuboid(-3,-10,-6,6,5,7),ModelTransform.pivot(0,0,-12));
            ModelPartData neck=neckBase.addChild("neck",ModelPartBuilder.create()
                .uv(0,110).cuboid(-6,-5,-16,12,11,17)
                .uv(100,110).cuboid(-2,-10,-14,4,5,12),ModelTransform.pivot(0,0,-9));
            ModelPartData head=neck.addChild("head",ModelPartBuilder.create()
                .uv(0,150).cuboid(-7,-6,-12,14,12,14)
                .uv(64,150).cuboid(-6,-2,-21,12,7,10)
                .uv(112,150).cuboid(-5,-4,-20,10,3,8)
                .uv(160,150).cuboid(-8,-11,-3,4,8,5)
                .uv(160,150).cuboid(4,-11,-3,4,8,5)
                .uv(190,150).cuboid(-9,-16,-1,3,7,4)
                .uv(190,150).cuboid(6,-16,-1,3,7,4)
                .uv(220,150).cuboid(-10,-2,-8,3,4,8)
                .uv(220,150).cuboid(7,-2,-8,3,4,8)
                .uv(250,150).cuboid(-7,-3,-12,3,2,1)
                .uv(250,150).cuboid(4,-3,-12,3,2,1),
                ModelTransform.pivot(0,-1,-15));
            head.addChild("jaw",ModelPartBuilder.create()
                .uv(0,190).cuboid(-6,0,-15,12,3,15)
                .uv(62,190).cuboid(-5,-3,-13,2,3,2)
                .uv(62,190).cuboid(3,-3,-13,2,3,2)
                .uv(62,190).cuboid(-5,-2,-7,2,3,2)
                .uv(62,190).cuboid(3,-2,-7,2,3,2),ModelTransform.pivot(0,5,-5));
            for(int side : new int[]{-1,1}) {
                int s=side;
                ModelPartData wing=root.addChild(s==1?"left_wing":"right_wing",ModelPartBuilder.create()
                    .uv(0,230).cuboid(s==1?0:-30,-2,-5,30,4,5)
                    .uv(80,230).cuboid(s==1?1:-30,1,0,29,1,24)
                    .uv(0,230).cuboid(s==1?4:-34,-1,9,30,2,2)
                    .uv(150,230).cuboid(s==1?1:-20,1,24,19,1,7)
                    .uv(0,230).cuboid(s==1?2:-32,-1,22,30,2,2),
                    ModelTransform.pivot(s*9,-3,-8));
                ModelPartData wingTip=wing.addChild("tip",ModelPartBuilder.create()
                    .uv(0,280).cuboid(s==1?0:-24,-1,-2,24,3,4)
                    .uv(62,280).cuboid(s==1?0:-23,1,2,23,1,15)
                    .uv(150,280).cuboid(s==1?0:-13,1,17,13,1,7)
                    .uv(0,280).cuboid(s==1?0:-24,-1,15,24,2,2)
                    .uv(220,280).cuboid(s==1?21:-26,-2,-4,5,3,5),
                    ModelTransform.pivot(s*29,0,-2));
                for(int digit=0;digit<3;digit++) {
                    wing.addChild("finger_"+digit,ModelPartBuilder.create().uv(320,80).cuboid(s>0?0:-16,-0.5f,0,16,1,2).uv(320,90).cuboid(s>0?0:-15,0.5f,2,15,1,7),ModelTransform.pivot(s*(8+digit*6),0,5+digit*7));
                    wingTip.addChild("finger_"+digit,ModelPartBuilder.create().uv(320,80).cuboid(s>0?0:-9,-0.5f,0,9,1,2),ModelTransform.pivot(s*(4+digit*5),0,5+digit*4));
                }
            }
            ModelPartData tail=root.addChild("tail",ModelPartBuilder.create()
                .uv(0,325).cuboid(-6,-4,0,12,9,20)
                .uv(80,325).cuboid(-2,-10,2,4,6,8),ModelTransform.pivot(0,3,15));
            ModelPartData mid=tail.addChild("mid",ModelPartBuilder.create()
                .uv(0,365).cuboid(-4,-3,0,8,7,19)
                .uv(80,365).cuboid(-2,-8,5,4,5,7),ModelTransform.pivot(0,0,19));
            ModelPartData tip=mid.addChild("tip",ModelPartBuilder.create()
                .uv(0,405).cuboid(-3,-2,0,6,5,17)
                .uv(80,405).cuboid(-3,-5,12,6,4,9),ModelTransform.pivot(0,0,18));
            ModelPartData end=tip.addChild("end",ModelPartBuilder.create().uv(320,120).cuboid(-2,-2,0,4,4,12).uv(365,120).cuboid(-3,-5,9,6,4,6),ModelTransform.pivot(0,0,16));
            for(int x : new int[]{-7,7}) for(int z : new int[]{-9,11}) {
                ModelPartData leg=root.addChild("leg_"+x+"_"+z,ModelPartBuilder.create()
                    .uv(130,325).cuboid(-4,-1,-4,8,8,8),ModelTransform.pivot(x,8,z));
                leg.addChild("foot",ModelPartBuilder.create().uv(180,325).cuboid(-3,0,-3,6,8,6)
                    .uv(220,325).cuboid(-4,7,-7,8,4,10)
                    .uv(280,325).cuboid(-4,8,-10,2,2,4)
                    .uv(280,325).cuboid(-1,8,-10,2,2,4)
                    .uv(280,325).cuboid(2,8,-10,2,2,4),ModelTransform.pivot(0,6,0));
            }
            if(primordial){
                end.addChild("stinger",ModelPartBuilder.create().uv(410,150).cuboid(-2,-2,0,4,4,15)
                    .uv(410,180).cuboid(-5,-4,10,10,3,8),ModelTransform.pivot(0,0,11));
                neck.addChild("gorget",ModelPartBuilder.create().uv(410,200).cuboid(-7,-7,-13,14,4,10),ModelTransform.pivot(0,0,0));
                root.addChild("chestplate",ModelPartBuilder.create().uv(410,225).cuboid(-9,-7,-4,18,14,5),ModelTransform.pivot(0,3,-13));
                for(int i=0;i<4;i++){
                    root.addChild("spine_"+i,ModelPartBuilder.create().uv(410,265).cuboid(-2,-12,-3,4,12,6)
                        .uv(440,265).cuboid(-3,-7,-4,6,6,8),ModelTransform.pivot(0,-6,-10+i*7));
                }
                for(int s:new int[]{-1,1}){
                    head.addChild("crown_"+s,ModelPartBuilder.create().uv(410,0).cuboid(s>0?4:-8,-23,-2,4,13,5)
                        .uv(410,24).cuboid(s>0?8:-11,-16,2,3,9,6),ModelTransform.pivot(0,-1,0));
                    root.addChild("shoulder_"+s,ModelPartBuilder.create().uv(410,48).cuboid(-3,-8,-4,6,9,10),ModelTransform.pivot(s*11,-2,-5));
                    ModelPartData wing=root.getChild(s==1?"left_wing":"right_wing");
                    wing.addChild("secondary",ModelPartBuilder.create().uv(410,300).cuboid(s>0?0:-16,0,0,16,1,16).uv(410,340).cuboid(s>0?0:-18,-1,0,18,2,2),ModelTransform.pivot(s*12,0,22));
                    head.addChild("cheek_"+s,ModelPartBuilder.create().uv(410,365).cuboid(s>0?0:-5,-2,-8,5,4,9),ModelTransform.pivot(s*6,1,-1));
                }
                // A second pair of independently animated wings changes the silhouette,
                // plus a broken floating crown and a luminous chest core.
                for(int side:new int[]{-1,1}){
                    ModelPartData rear=root.addChild("rear_wing_"+side,ModelPartBuilder.create()
                        .uv(0,448).cuboid(side>0?0:-27,-1,-3,27,3,5)
                        .uv(65,448).cuboid(side>0?0:-26,1,2,26,1,19)
                        .uv(0,448).cuboid(side>0?0:-27,-1,18,27,2,2),ModelTransform.pivot(side*10,-1,11));
                    rear.addChild("tip",ModelPartBuilder.create()
                        .uv(0,480).cuboid(side>0?0:-18,-1,-2,18,2,3)
                        .uv(52,480).cuboid(side>0?0:-17,1,1,17,1,11),ModelTransform.pivot(side*26,0,0));
                    head.addChild("brow_"+side,ModelPartBuilder.create()
                        .uv(140,448).cuboid(side>0?0:-8,-2,-4,8,3,5),ModelTransform.pivot(side*1,-5,-11));
                }
                ModelPartData halo=root.addChild("halo",ModelPartBuilder.create(),ModelTransform.pivot(0,-29,-6));
                for(int i=0;i<8;i++){
                    double angle=i*Math.PI/4;
                    ModelPartData segment=halo.addChild("segment_"+i,ModelPartBuilder.create()
                        .uv(185,448).cuboid(-2,-2,-6,4,4,12),ModelTransform.of((float)(18*Math.cos(angle)),0,(float)(18*Math.sin(angle)),0,(float)-angle,0));
                }
                // The second crown surrounds the head rather than the torso.
                ModelPartData crown=head.addChild("astral_crown",ModelPartBuilder.create(),ModelTransform.pivot(0,-17,-5));
                for(int i=0;i<6;i++){
                    double angle=i*Math.PI/3;
                    crown.addChild("shard_"+i,ModelPartBuilder.create()
                        .uv(320,448).cuboid(-2,-6,-2,4,12,4)
                        .uv(345,448).cuboid(-1,-9,-1,2,3,2),ModelTransform.of((float)(13*Math.cos(angle)),0,(float)(13*Math.sin(angle)),0,(float)angle,0));
                }
                for(int side:new int[]{-1,1}){
                    ModelPartData armor=root.addChild("mantle_"+side,ModelPartBuilder.create()
                        .uv(320,475).cuboid(-5,-4,-7,10,5,14)
                        .uv(370,475).cuboid(-3,-10,-4,6,7,8),ModelTransform.pivot(side*12,-5,-10));
                    armor.addChild("tip",ModelPartBuilder.create().uv(410,448).cuboid(-2,-8,-2,4,10,5),ModelTransform.pivot(side*5,-1,2));
                    ModelPartData wing=root.getChild(side==1?"left_wing":"right_wing").getChild("tip");
                    wing.addChild("blade",ModelPartBuilder.create()
                        .uv(410,475).cuboid(side>0?0:-15,-1,-2,15,2,5)
                        .uv(450,475).cuboid(side>0?0:-14,1,3,14,1,12),ModelTransform.pivot(side*23,0,0));
                    head.addChild("tusk_"+side,ModelPartBuilder.create()
                        .uv(385,448).cuboid(-1,-1,-5,2,3,9)
                        .uv(385,462).cuboid(-1,-4,-6,2,4,3),ModelTransform.pivot(side*7,4,-13));
                }
                ModelPartData stinger=end.getChild("stinger");
                stinger.addChild("tail_blade",ModelPartBuilder.create()
                    .uv(410,420).cuboid(-7,-2,0,14,4,11)
                    .uv(465,420).cuboid(-2,-4,6,4,8,10),ModelTransform.pivot(0,0,13));
                root.addChild("heart_core",ModelPartBuilder.create().uv(230,448).cuboid(-4,-4,-3,8,8,6),ModelTransform.pivot(0,3,-19));
                root.addChild("spine_crown",ModelPartBuilder.create().uv(410,80).cuboid(-3,-22,-9,6,14,9)
                    .uv(410,110).cuboid(-2,-18,2,4,10,7),ModelTransform.pivot(0,0,0));
            }
            return TexturedModelData.of(data,512,512);
        }
        @Override public ModelPart getPart(){return root;}
        @Override public void setAngles(DragonFatherEntity entity,float limbAngle,float limbDistance,float animationProgress,float headYaw,float headPitch) {
            boolean rage=entity.getHealth()<=entity.getMaxHealth()/2;
            float t=animationProgress*(rage?0.34f:0.23f);
            int pose=entity.getAttackPose();
            diveBlend=MathHelper.lerp(0.18f,diveBlend,pose==2?1f:0f);
            chargeBlend=MathHelper.lerp(0.18f,chargeBlend,pose==1?1f:0f);
            pulseBlend=MathHelper.lerp(0.18f,pulseBlend,pose==3?1f:0f);
            float dive=diveBlend,charge=chargeBlend,pulse=pulseBlend;
            float flap=MathHelper.cos(t)*(0.58f-dive*0.36f)+pulse*0.18f;
            left.roll=flap;right.roll=-flap;
            left.yaw=0.10f+MathHelper.sin(t)*0.12f+dive*0.48f;right.yaw=-left.yaw;
            leftTip.roll=MathHelper.cos(t-0.7f)*0.36f;rightTip.roll=-leftTip.roll;
            leftTip.yaw=0.15f+MathHelper.sin(t-0.5f)*0.16f;rightTip.yaw=-leftTip.yaw;
            neckBase.pitch=MathHelper.sin(animationProgress*0.10f)*0.10f-charge*0.15f;
            neck.pitch=MathHelper.sin(animationProgress*0.10f-0.6f)*0.13f+charge*0.10f+dive*0.18f;
            head.pitch=MathHelper.clamp(headPitch*0.008f,-0.22f,0.22f)-neck.pitch*0.55f;
            head.yaw=MathHelper.clamp(headYaw*0.008f,-0.25f,0.25f);
            jaw.pitch=0.11f+MathHelper.sin(animationProgress*0.15f)*0.07f+(rage?0.08f:0)+charge*0.55f+pulse*0.30f;
            tail.yaw=MathHelper.sin(animationProgress*0.12f)*0.23f;
            tailMid.yaw=MathHelper.sin(animationProgress*0.12f-0.7f)*0.25f;
            tailTip.yaw=MathHelper.sin(animationProgress*0.12f-1.4f)*0.29f;
            tail.pitch=0.10f;tailMid.pitch=MathHelper.cos(t-0.4f)*0.08f;
            tailTip.pitch=MathHelper.cos(t-0.9f)*0.12f;
            tailEnd.yaw=MathHelper.sin(animationProgress*0.12f-2.1f)*0.35f;
            tailEnd.pitch=MathHelper.cos(t-1.6f)*0.15f;
            for(int s:new int[]{-1,1}) for(int i=0;i<3;i++) {
                ModelPart wing=s==1?left:right, tipPart=s==1?leftTip:rightTip;
                wing.getChild("finger_"+i).yaw=s*(0.12f+i*0.08f+MathHelper.sin(t-i*0.4f)*0.09f);
                wing.getChild("finger_"+i).roll=s*MathHelper.cos(t-i*0.4f)*0.10f;
                tipPart.getChild("finger_"+i).roll=s*MathHelper.cos(t-0.8f-i*0.4f)*0.12f;
            }
            root.pitch=(float)MathHelper.clamp(-entity.getVelocity().y*0.35,-0.20,0.20)+dive*0.14f;
            root.roll=MathHelper.sin(animationProgress*0.07f)*0.06f;
            if(entity.deathTime>0){float fall=Math.min(1,entity.deathTime/20f);root.roll=fall*0.65f;root.pitch=fall*0.45f;left.roll=-fall*0.8f;right.roll=fall*0.8f;jaw.pitch=0.35f;}
            root.pivotY=MathHelper.sin(t)*0.7f;
            root.roll+=MathHelper.clamp(entity.getVelocity().length()>0.05?MathHelper.sin(t*0.4f)*0.12f:0,-0.2f,0.2f);
            if(entity.isPrimordial()){
                float phase=1-entity.getHealth()/entity.getMaxHealth();
                // A broad hovering pose during charge, with independently moving armor.
                float hover=Math.max(charge,pulse);
                left.roll-=hover*0.25f;right.roll+=hover*0.25f;
                leftTip.yaw-=hover*0.24f;rightTip.yaw+=hover*0.24f;
                neckBase.pitch-=hover*0.18f;
                neck.yaw=MathHelper.sin(animationProgress*0.08f)*0.13f*(1-hover);
                head.pitch-=pulse*0.22f;
                ModelPart crown=head.getChild("astral_crown");
                crown.yaw=-animationProgress*(0.025f+phase*0.045f);
                crown.pivotY=-17-MathHelper.sin(t*0.7f)*1.3f-hover*4;
                for(int i=0;i<6;i++){
                    ModelPart shard=crown.getChild("shard_"+i);
                    shard.pitch=MathHelper.sin(t+i*1.05f)*0.24f;
                    shard.roll=0.15f+phase*0.22f+hover*0.2f;
                }
                for(int side:new int[]{-1,1}){
                    ModelPart mantle=root.getChild("mantle_"+side);
                    mantle.roll=side*(0.15f+MathHelper.cos(t)*0.16f+hover*0.38f);
                    mantle.getChild("tip").pitch=MathHelper.sin(t-0.8f)*0.2f;
                    (side==1?leftTip:rightTip).getChild("blade").roll=side*(MathHelper.cos(t-1.6f)*0.32f-dive*0.25f);
                    head.getChild("tusk_"+side).yaw=side*hover*0.12f;
                }
                ModelPart tailBlade=tailEnd.getChild("stinger").getChild("tail_blade");
                tailBlade.roll=MathHelper.sin(animationProgress*0.10f-3.1f)*0.24f;
                tailBlade.yaw=MathHelper.cos(animationProgress*0.12f-3.4f)*0.35f;
                ModelPart halo=root.getChild("halo");
                halo.yaw=animationProgress*(0.012f+phase*0.022f);
                halo.pitch=0.15f+MathHelper.sin(t*0.4f)*0.12f;
                halo.pivotY=-29+MathHelper.sin(t)*1.3f;
                for(int i=0;i<8;i++){ModelPart segment=halo.getChild("segment_"+i);segment.roll=MathHelper.sin(t+i*0.7f)*0.16f+pulse*0.3f;}
                ModelPart heart=root.getChild("heart_core");
                float beat=1+MathHelper.sin(t*2)*0.08f+charge*0.25f+pulse*0.28f;
                heart.xScale=beat;heart.yScale=beat;heart.zScale=beat;
                for(int side:new int[]{-1,1}){
                    ModelPart rear=root.getChild("rear_wing_"+side);
                    rear.roll=side*(MathHelper.cos(t-1.2f)*0.53f+pulse*0.23f);
                    rear.yaw=side*(0.18f+dive*0.65f);
                    rear.getChild("tip").roll=side*MathHelper.cos(t-1.8f)*0.38f;
                    head.getChild("brow_"+side).roll=side*(charge*0.12f+phase*0.08f);
                }
                tailEnd.getChild("stinger").yaw=MathHelper.sin(animationProgress*0.12f-2.8f)*0.40f;
                tailEnd.getChild("stinger").pitch=MathHelper.cos(t-2.1f)*0.22f;
                neck.getChild("gorget").pitch=-charge*0.20f+MathHelper.sin(t)*0.05f;
                root.getChild("chestplate").pitch=charge*0.18f+pulse*0.12f;
                for(int i=0;i<4;i++)root.getChild("spine_"+i).pitch=MathHelper.sin(t-i*0.5f)*0.10f+phase*0.15f;
                for(int side:new int[]{-1,1}){
                    head.getChild("crown_"+side).roll=side*(0.08f+phase*0.16f+pulse*0.22f);
                    head.getChild("cheek_"+side).yaw=side*charge*0.22f;
                    root.getChild("shoulder_"+side).roll=side*(MathHelper.cos(t)*0.12f+charge*0.14f);
                    (side==1?left:right).getChild("secondary").roll=side*(MathHelper.cos(t-0.8f)*0.24f-dive*0.30f);
                }
            }
            if(entity.isPrimordial()&&entity.deathTime>0){
                float fall=Math.min(1,entity.deathTime/20f);
                root.roll=fall*1.1f;root.pitch=fall*0.65f;
                root.getChild("halo").pivotY=-29-fall*12;
                head.getChild("astral_crown").pivotY=-17-fall*9;
                left.roll=-fall*1.0f;right.roll=fall*1.0f;
                for(int side:new int[]{-1,1})root.getChild("rear_wing_"+side).roll=-side*fall*0.8f;
                jaw.pitch=0.55f+fall*0.3f;
            }
            for(int x:new int[]{-7,7}) for(int z:new int[]{-9,11}) {
                ModelPart leg=root.getChild("leg_"+x+"_"+z);
                leg.pitch=(z<0?0.30f:-0.35f)+MathHelper.sin(t+(z<0?0:1.5f))*0.10f;
                leg.getChild("foot").pitch=z<0?-0.35f:0.55f;
            }
        }
    }
}
