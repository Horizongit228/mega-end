package io.github.horizongit228.megaend;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.FlyingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundEvent;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;

public final class DragonFatherEntity extends FlyingEntity {
    private final ServerBossBar bossBar;
    private static final TrackedData<Integer> ATTACK_POSE=DataTracker.registerData(DragonFatherEntity.class,TrackedDataHandlerRegistry.INTEGER);
    private BlockPos arena;
    private boolean rageAnnounced;
    private int announcedPhase;
    private int attackClock;
    public DragonFatherEntity(EntityType<? extends DragonFatherEntity> type, World world) {
        super(type, world);
        bossBar=new ServerBossBar(Text.translatable(isPrimordial()?"entity.mega_end.primordial_dragon":"entity.mega_end.dragon_father"),isPrimordial()?BossBar.Color.YELLOW:BossBar.Color.PURPLE,BossBar.Style.PROGRESS);
        setNoGravity(true);
        setPersistent();
        experiencePoints = isPrimordial()?1500:500;
    }
    @Override protected void initDataTracker(DataTracker.Builder builder){super.initDataTracker(builder);builder.add(ATTACK_POSE,0);}
    public boolean isPrimordial(){return getType()==DragonBoss.PRIMORDIAL;}
    public int getAttackPose(){return dataTracker.get(ATTACK_POSE);}
    public void setArena(BlockPos pos){this.arena=pos.toImmutable();}
    @Override protected SoundEvent getAmbientSound(){return SoundEvents.ENTITY_ENDER_DRAGON_AMBIENT;}
    @Override protected SoundEvent getHurtSound(DamageSource source){return SoundEvents.ENTITY_ENDER_DRAGON_HURT;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.ENTITY_ENDER_DRAGON_DEATH;}
    @Override protected float getSoundVolume(){return 2.5f;}
    @Override public float getSoundPitch(){return isPrimordial()?0.45f:0.62f;}
    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 600)
            .add(EntityAttributes.GENERIC_ARMOR, 10)
            .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 3)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 96)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30);
    }
    @Override public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        bossBar.addPlayer(player);
    }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bossBar.removePlayer(player);
    }
    @Override public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if(!isAlive()){
            if(isPrimordial()&&deathTime>0&&deathTime%3==0){
                world.spawnParticles(ParticleTypes.END_ROD,getX(),getY()+2,getZ(),24,2.4,1.8,2.4,0.17);
                world.spawnParticles(ParticleTypes.DRAGON_BREATH,getX(),getY()+2,getZ(),16,2,1.4,2,0.09);
            }
            return;
        }
        if (arena == null) arena = getBlockPos();
        bossBar.setPercent(getHealth()/getMaxHealth());
        boolean primordial=isPrimordial();
        int phase=primordial?(getHealth()<=getMaxHealth()/3?2:getHealth()<=getMaxHealth()*2/3?1:0):(getHealth()<=getMaxHealth()/2?1:0);
        boolean enraged=phase>0;
        bossBar.setColor(phase==2?BossBar.Color.RED:primordial?(phase==1?BossBar.Color.WHITE:BossBar.Color.YELLOW):enraged?BossBar.Color.RED:BossBar.Color.PURPLE);
        if(primordial&&phase>announcedPhase){
            announcedPhase=phase;
            playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,5f,0.42f);
            world.spawnParticles(ParticleTypes.END_ROD,getX(),getY()+2,getZ(),120,3,2,3,0.13);
        }
        if(enraged&&!rageAnnounced){rageAnnounced=true;playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,4.0f,0.48f);world.spawnParticles(ParticleTypes.DRAGON_BREATH,getX(),getY()+1.8,getZ(),90,2,1.5,2,0.1);}
        if(age%(enraged?18:27)==0)playSound(SoundEvents.ENTITY_ENDER_DRAGON_FLAP,2.0f,enraged?0.8f:0.6f);
        PlayerEntity target = null;
        double best = 96*96;
        for (ServerPlayerEntity player : world.getPlayers()) {
            double dist = squaredDistanceTo(player);
            if (player.isAlive() && !player.isCreative() && !player.isSpectator()
                && player.squaredDistanceTo(arena.getX()+0.5, arena.getY(), arena.getZ()+0.5) <= 96*96 && dist < best) {
                best=dist; target=player;
            }
        }
        attackClock++;
        double angle = age * (enraged ? 0.045 : 0.032);
        int cycle = attackClock % 160;
        boolean swoop = target != null && cycle >= 100 && cycle < 145;
        double cx = target == null ? arena.getX()+0.5 : target.getX();
        double cz = target == null ? arena.getZ()+0.5 : target.getZ();
        double radius = target == null ? 8 : enraged ? 11 : 15;
        double x = swoop ? cx : cx+Math.cos(angle)*radius;
        double z = swoop ? cz : cz+Math.sin(angle)*radius;
        int ground = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MathHelper.floor(x), MathHelper.floor(z));
        double surface = Math.max(ground, arena.getY()-5);
        double y = swoop ? Math.max(surface+0.5,target.getY()+0.4) : Math.max(surface+6,target == null ? arena.getY()+6 : target.getY()+7);
        Vec3d delta = new Vec3d(x-getX(), y-getY(), z-getZ());
        double speed = (swoop ? 0.75 : enraged ? 0.52 : 0.36)*(primordial?1.18+phase*0.10:1);
        Vec3d desired = delta.lengthSquared() < 0.6 ? Vec3d.ZERO : delta.normalize().multiply(speed);
        setVelocity(getVelocity().multiply(0.82).add(desired.multiply(0.18)));
        if (horizontalCollision) setVelocity(getVelocity().add(0,0.22,0));
        Vec3d motion=getVelocity();
        if (motion.horizontalLengthSquared()>0.002) {
            float yaw=(float)(MathHelper.atan2(motion.z,motion.x)*180/Math.PI)-90;
            setYaw(yaw); bodyYaw=yaw; headYaw=yaw;
        }
        if(primordial&&age%4==0){world.spawnParticles(ParticleTypes.END_ROD,getX()-getVelocity().x*3,getY()+2,getZ()-getVelocity().z*3,phase==2?14:7,2,0.7,2,0.04);}
        if (age % 7 == 0) world.spawnParticles(enraged ? ParticleTypes.DRAGON_BREATH : ParticleTypes.REVERSE_PORTAL,
                getX(),getY()+1.3,getZ(),enraged?12:5,1.8,0.6,1.8,0.015);
        if (target == null) {dataTracker.set(ATTACK_POSE,0);return;}
        int interval = primordial?(phase==2?32:phase==1?46:65):enraged?48:80;
        int pose=(primordial&&phase==2&&attackClock%100>=80)||enraged&&attackClock%120>=108?3:swoop?2:attackClock%interval>=interval-12?1:0;
        dataTracker.set(ATTACK_POSE,pose);
        if(primordial&&pose!=0&&attackClock%4==0){
            double radiusFx=pose==2?2.3:3.0;
            for(int i=0;i<6;i++){
                double a=age*0.12+i*Math.PI/3;
                world.spawnParticles(phase==2?ParticleTypes.DRAGON_BREATH:ParticleTypes.END_ROD,
                    getX()+Math.cos(a)*radiusFx,getY()+2+Math.sin(age*0.2+i)*0.7,getZ()+Math.sin(a)*radiusFx,1,0.1,0.1,0.1,0.02);
            }
        }
        if(swoop&&cycle==100)playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,3.0f,0.72f);
        if (attackClock % interval == interval-12) {
            world.spawnParticles(ParticleTypes.DRAGON_BREATH,getX(),getY()+1.6,getZ(),24,1,0.6,1,0.04);
            playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 3.0f, 0.65f);
        }
        if (attackClock % interval == 0 && best < 48*48 && canSee(target)) {
            Vec3d from = getPos().add(0,1.5,0);
            Vec3d direction = target.getEyePos().subtract(from).normalize();
            Vec3d launch = from.add(direction.multiply(primordial?4.5:3.0));
            DragonFireballEntity ball = new DragonFireballEntity(world,this,direction);
            ball.setPosition(launch.x,launch.y,launch.z);
            world.spawnEntity(ball);
            if(primordial&&phase>=1)for(int side:new int[]{-1,1}){
                Vec3d spread=direction.rotateY(side*0.16f);
                DragonFireballEntity extra=new DragonFireballEntity(world,this,spread);
                Vec3d start=from.add(spread.multiply(4.5));
                extra.setPosition(start.x,start.y,start.z);world.spawnEntity(extra);
            }
            playSound(SoundEvents.ENTITY_ENDER_DRAGON_SHOOT,2.5f,0.65f);
        }
        if (swoop && best < 5.5*5.5 && attackClock%20==0) {
            if (target.damage(world.getDamageSources().mobAttack(this),primordial?24+phase*6:enraged?20:14)) {
                Vec3d push=target.getPos().subtract(getPos()).normalize();
                target.addVelocity(push.x*0.8,0.35,push.z*0.8);
            }
        }
        if(primordial&&phase==2&&attackClock%100==80){
            world.spawnParticles(ParticleTypes.END_ROD,target.getX(),target.getY()+0.3,target.getZ(),40,2,0.1,2,0.04);
        }
        if(primordial&&phase==2&&attackClock%100==0&&best<32*32&&canSee(target)){
            target.damage(world.getDamageSources().magic(),16);
            world.spawnParticles(ParticleTypes.EXPLOSION,target.getX(),target.getY()+0.5,target.getZ(),8,0.8,0.5,0.8,0.02);
            playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,3f,0.5f);
        }
        if (enraged && attackClock%120==0) {
            world.spawnParticles(ParticleTypes.DRAGON_BREATH,getX(),getY()+1,getZ(),45,2,1,2,0.1);
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.isAlive()&&!player.isCreative()&&!player.isSpectator()&&squaredDistanceTo(player)<(primordial?196:81))
                    player.damage(world.getDamageSources().magic(),primordial?18+phase*4:12);
            }
        }
    }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if(arena!=null) nbt.putLong("Arena",arena.asLong());
        nbt.putInt("AttackClock",attackClock);
        nbt.putBoolean("RageAnnounced",rageAnnounced);
        nbt.putInt("AnnouncedPhase",announcedPhase);
    }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if(nbt.contains("Arena")) arena=BlockPos.fromLong(nbt.getLong("Arena"));
        attackClock=nbt.getInt("AttackClock");
        rageAnnounced=nbt.getBoolean("RageAnnounced");
        announcedPhase=nbt.getInt("AnnouncedPhase");
        setNoGravity(true);
    }
}
