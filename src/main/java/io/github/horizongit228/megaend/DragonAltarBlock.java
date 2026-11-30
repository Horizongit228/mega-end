package io.github.horizongit228.megaend;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.Difficulty;

public final class DragonAltarBlock extends BlockWithEntity {
    public static final MapCodec<DragonAltarBlock> CODEC=createCodec(DragonAltarBlock::new);
    public DragonAltarBlock(Settings settings){super(settings);}
    @Override protected MapCodec<? extends BlockWithEntity> getCodec(){return CODEC;}
    @Override protected BlockRenderType getRenderType(BlockState state){return BlockRenderType.MODEL;}
    @Override public BlockEntity createBlockEntity(BlockPos pos,BlockState state){return new AltarEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world,BlockState state,BlockEntityType<T> type){
        return world.isClient?null:validateTicker(type,DragonExpansion.ALTAR_TYPE,AltarEntity::tick);
    }
    public static final class AltarEntity extends BlockEntity {
        public AltarEntity(BlockPos pos,BlockState state){super(DragonExpansion.ALTAR_TYPE,pos,state);}
        public static void tick(World world,BlockPos pos,BlockState state,AltarEntity altar){
            if(!(world instanceof ServerWorld server)||!world.getRegistryKey().equals(World.END)||world.getTime()%20!=0||world.getDifficulty()==Difficulty.PEACEFUL)return;
            PlayerEntity visitor=null;
            for(var player:server.getPlayers())if(player.isAlive()&&!player.isSpectator()&&player.squaredDistanceTo(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<48*48){visitor=player;break;}
            if(visitor==null)return;
            if(!server.getEntitiesByClass(DragonFatherEntity.class,new Box(pos).expand(96),DragonFatherEntity::isAlive).isEmpty())return;
            DragonFatherEntity dragon=DragonBoss.FATHER.create(server);
            if(dragon==null)return;
            dragon.refreshPositionAndAngles(pos.getX()+0.5,pos.getY()+9,pos.getZ()+0.5,visitor.getYaw(),0);
            dragon.setArena(pos);
            dragon.setHealth(dragon.getMaxHealth());
            if(!server.isSpaceEmpty(dragon)||!server.spawnEntity(dragon))return;
            server.setBlockState(pos,DragonExpansion.SPENT.getDefaultState(),Block.NOTIFY_ALL);
            dragon.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,4.0f,0.55f);
            server.spawnParticles(ParticleTypes.DRAGON_BREATH,pos.getX()+0.5,pos.getY()+2,pos.getZ()+0.5,100,2,2,2,0.07);
        }
    }
}
