package io.github.horizongit228.megaend;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
public final class EnderiteBow extends BowItem {
    public EnderiteBow(Settings settings){super(settings);}
    @Override protected void shoot(LivingEntity shooter,ProjectileEntity projectile,int index,float speed,float divergence,float yaw,LivingEntity target){
        super.shoot(shooter,projectile,index,speed*1.25f,divergence*0.65f,yaw,target);
        if(projectile instanceof PersistentProjectileEntity arrow) arrow.setDamage(arrow.getDamage()+1.5);
    }
    @Override public boolean canRepair(ItemStack stack,ItemStack ingredient){return ingredient.isOf(EnderiteEquipment.INGOT)||super.canRepair(stack,ingredient);}
}
