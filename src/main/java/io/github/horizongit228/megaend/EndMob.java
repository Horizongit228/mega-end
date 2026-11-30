package io.github.horizongit228.megaend;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public final class EndMob extends HostileEntity {
    public EndMob(EntityType<? extends EndMob> type,World world){super(type,world);experiencePoints=type==EndWildlife.SENTINEL?10:5;}
    public int variant(){return getType()==EndWildlife.CRAWLER?0:getType()==EndWildlife.SENTINEL?1:2;}
    @Override protected void initGoals(){
        goalSelector.add(0,new SwimGoal(this));
        goalSelector.add(2,new MeleeAttackGoal(this,1.1,true));
        goalSelector.add(5,new WanderAroundFarGoal(this,0.85));
        goalSelector.add(6,new LookAtEntityGoal(this,PlayerEntity.class,8));
        goalSelector.add(7,new LookAroundGoal(this));
        targetSelector.add(1,new RevengeGoal(this));
        targetSelector.add(2,new ActiveTargetGoal<>(this,PlayerEntity.class,true));
    }
    @Override public void tick(){
        super.tick();
        if(!(getWorld() instanceof ServerWorld world)||!isAlive())return;
        LivingEntity target=getTarget();
        if(variant()==2&&target!=null&&age%100==85&&squaredDistanceTo(target)<100&&squaredDistanceTo(target)>9){world.spawnParticles(ParticleTypes.REVERSE_PORTAL,getX(),getY()+0.5,getZ(),20,0.4,0.4,0.4,0.02);}
        if(variant()==0&&target!=null&&age%60==0&&squaredDistanceTo(target)<16&&isOnGround()){var d=target.getPos().subtract(getPos()).normalize();addVelocity(d.x*0.35,0.16,d.z*0.35);}
        if(variant()==2&&target!=null&&age%100==0&&squaredDistanceTo(target)<100&&squaredDistanceTo(target)>9&&isOnGround()){
            var direction=target.getPos().subtract(getPos()).normalize();
            addVelocity(direction.x*0.55,0.35,direction.z*0.55);
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,getX(),getY()+0.8,getZ(),15,0.3,0.5,0.3,0.05);
            playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT,0.7f,1.5f);
        }
        if(variant()==2&&!isOnGround()&&age%3==0)world.spawnParticles(ParticleTypes.REVERSE_PORTAL,getX(),getY()+0.8,getZ(),3,0.2,0.4,0.2,0.03);
        if(variant()==1&&age%24==0)world.spawnParticles(ParticleTypes.END_ROD,getX(),getY()+1.6,getZ(),2,0.3,0.3,0.3,0.01);
    }
    @Override protected SoundEvent getAmbientSound(){return variant()==0?SoundEvents.ENTITY_SILVERFISH_AMBIENT:variant()==1?SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME:SoundEvents.ENTITY_ENDERMAN_AMBIENT;}
    @Override protected SoundEvent getHurtSound(DamageSource source){return variant()==0?SoundEvents.ENTITY_SILVERFISH_HURT:variant()==1?SoundEvents.ENTITY_IRON_GOLEM_HURT:SoundEvents.ENTITY_ENDERMAN_HURT;}
    @Override protected SoundEvent getDeathSound(){return variant()==0?SoundEvents.ENTITY_SILVERFISH_DEATH:variant()==1?SoundEvents.ENTITY_IRON_GOLEM_DEATH:SoundEvents.ENTITY_ENDERMAN_DEATH;}
}
