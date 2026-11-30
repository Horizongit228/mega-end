package io.github.horizongit228.megaend;

import net.minecraft.block.Blocks;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class DragonSigilItem extends Item {
    private final boolean primordial;
    public DragonSigilItem(Settings settings){this(settings,false);}
    public DragonSigilItem(Settings settings,boolean primordial){super(settings);this.primordial=primordial;}
    @Override public ActionResult useOnBlock(ItemUsageContext context) {
        World world=context.getWorld();
        PlayerEntity player=context.getPlayer();
        if(player==null) return ActionResult.FAIL;
        if(world.isClient) return ActionResult.SUCCESS;
        if(!(world instanceof ServerWorld server)) return ActionResult.FAIL;
        if(!world.getRegistryKey().equals(World.END)) {
            player.sendMessage(Text.translatable("message.mega_end.sigil_end"),true); return ActionResult.FAIL;
        }
        EnderDragonFight fight=server.getEnderDragonFight();
        if(!player.isCreative() && (fight==null || !fight.hasPreviouslyKilled())) {
            player.sendMessage(Text.translatable("message.mega_end.sigil_defeat"),true); return ActionResult.FAIL;
        }
        BlockPos pos=context.getBlockPos();
        if(!world.getBlockState(pos).isOf(Blocks.END_STONE)) {
            player.sendMessage(Text.translatable("message.mega_end.sigil_ground"),true); return ActionResult.FAIL;
        }
        if(!server.getEntitiesByClass(DragonFatherEntity.class,new Box(pos).expand(128),d->d.isAlive()&&d.isPrimordial()==primordial).isEmpty()) {
            player.sendMessage(Text.translatable("message.mega_end.sigil_active"),true); return ActionResult.FAIL;
        }
        DragonFatherEntity dragon=(primordial?DragonBoss.PRIMORDIAL:DragonBoss.FATHER).create(server);
        if(dragon==null) return ActionResult.FAIL;
        dragon.refreshPositionAndAngles(pos.getX()+0.5,pos.getY()+(primordial?9:5),pos.getZ()+0.5,player.getYaw(),0);
        dragon.setArena(pos);
        dragon.setHealth(dragon.getMaxHealth());
        if(!server.isSpaceEmpty(dragon) || !server.spawnEntity(dragon)) {
            player.sendMessage(Text.translatable("message.mega_end.sigil_space"),true); return ActionResult.FAIL;
        }
        if(!player.isCreative()) context.getStack().decrement(1);
        return ActionResult.SUCCESS;
    }
}
