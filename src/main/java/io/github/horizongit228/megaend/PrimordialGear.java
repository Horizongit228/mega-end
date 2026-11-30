package io.github.horizongit228.megaend;

import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.*;
import net.minecraft.entity.effect.*;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

public final class PrimordialGear {
    public static Item INGOT,BOW,SHIELD;
    private static final ThreadLocal<Boolean> EXTRA_MINING=ThreadLocal.withInitial(()->false);
    private static Identifier id(String path){return Identifier.of("mega_end",path);}
    private static Item item(String name,Item item){return Registry.register(Registries.ITEM,id(name),item);}
    private static Item.Settings settings(){return new Item.Settings().fireproof().rarity(Rarity.EPIC);}
    private static final ToolMaterial MATERIAL=new ToolMaterial(){
        public int getDurability(){return 5200;}
        public float getMiningSpeedMultiplier(){return 18f;}
        public float getAttackDamage(){return 10f;}
        public TagKey<Block> getInverseTag(){return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;}
        public int getEnchantability(){return 30;}
        public Ingredient getRepairIngredient(){return Ingredient.ofItems(INGOT);}
    };
    private static Item.Settings tool(float damage,float speed){return settings().attributeModifiers(MiningToolItem.createAttributeModifiers(MATERIAL,damage,speed));}
    private static final ToolMaterial BLADE_MATERIAL=new ToolMaterial(){
        public int getDurability(){return 9999;}
        public float getMiningSpeedMultiplier(){return 18f;}
        public float getAttackDamage(){return 10f;}
        public TagKey<Block> getInverseTag(){return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;}
        public int getEnchantability(){return 30;}
        public Ingredient getRepairIngredient(){return Ingredient.ofItems(INGOT);}
    };
    public static void register(){
        item("primordial_shard",new Item(settings()));
        INGOT=item("primordial_ingot",new Item(settings()));
        item("reinforced_core",new Item(settings()));
        item("primordial_plate",new Item(settings()));
        item("primordial_sword",new SwordItem(MATERIAL,settings().attributeModifiers(SwordItem.createAttributeModifiers(MATERIAL,7,-2.4f))){
            @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){
                boolean result=super.postHit(stack,target,attacker);
                sweep(attacker,target,4,8);
                if(target instanceof DragonFatherEntity&&attacker.getWorld() instanceof ServerWorld world)target.damage(world.getDamageSources().magic(),24);
                return result;
            }
        });
        // Player base attack damage (1) + material (10) + sword modifier (989) = 1000.
        item("primordial_blade",new SwordItem(BLADE_MATERIAL,settings()
                .attributeModifiers(SwordItem.createAttributeModifiers(BLADE_MATERIAL,989,-2.4f))){
            @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){
                boolean result=super.postHit(stack,target,attacker);
                sweep(attacker,target,6,40);
                if(attacker.getWorld() instanceof ServerWorld world){
                    world.spawnParticles(ParticleTypes.END_ROD,target.getX(),target.getY()+0.8,target.getZ(),36,0.8,0.8,0.8,0.15);
                    world.spawnParticles(ParticleTypes.DRAGON_BREATH,target.getX(),target.getY()+0.8,target.getZ(),24,0.7,0.7,0.7,0.09);
                    attacker.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,0.8f,1.3f);
                }
                return result;
            }
        });
        item("primordial_pickaxe",new PickaxeItem(MATERIAL,tool(2,-2.8f)){
            @Override public boolean postMine(ItemStack stack,World world,BlockState state,BlockPos pos,LivingEntity miner){
                boolean result=super.postMine(stack,world,state,pos,miner);mineArea(stack,world,state,pos,miner,BlockTags.PICKAXE_MINEABLE);return result;
            }
        });
        item("primordial_axe",new AxeItem(MATERIAL,tool(8,-3.0f)){
            @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){boolean result=super.postHit(stack,target,attacker);sweep(attacker,target,3.5,12);return result;}
        });
        item("primordial_shovel",new ShovelItem(MATERIAL,tool(2.5f,-3.0f)){
            @Override public boolean postMine(ItemStack stack,World world,BlockState state,BlockPos pos,LivingEntity miner){
                boolean result=super.postMine(stack,world,state,pos,miner);mineArea(stack,world,state,pos,miner,BlockTags.SHOVEL_MINEABLE);return result;
            }
        });
        item("primordial_hoe",new HoeItem(MATERIAL,tool(-7,0f)){
            @Override public ActionResult useOnBlock(ItemUsageContext context){
                ActionResult result=super.useOnBlock(context);
                if(result.isAccepted()&&context.getPlayer() instanceof ServerPlayerEntity player&&player.isSneaking()&&context.getWorld() instanceof ServerWorld world){
                    BlockPos center=context.getBlockPos();
                    for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                        if(dx==0&&dz==0)continue;
                        BlockPos pos=center.add(dx,0,dz);
                        BlockState state=world.getBlockState(pos);
                        if((state.isOf(Blocks.DIRT)||state.isOf(Blocks.GRASS_BLOCK))&&world.getBlockState(pos.up()).isAir()&&world.canPlayerModifyAt(player,pos)&&!context.getStack().isEmpty()){
                            world.setBlockState(pos,Blocks.FARMLAND.getDefaultState(),Block.NOTIFY_ALL);
                            context.getStack().damage(1,player,LivingEntity.getSlotForHand(context.getHand()));
                        }
                    }
                }
                return result;
            }
        });
        item("primordial_hammer",new PickaxeItem(MATERIAL,tool(12,-3.3f)){
            @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){boolean result=super.postHit(stack,target,attacker);sweep(attacker,target,5,16);return result;}
            @Override public boolean postMine(ItemStack stack,World world,BlockState state,BlockPos pos,LivingEntity miner){
                boolean result=super.postMine(stack,world,state,pos,miner);mineArea(stack,world,state,pos,miner,BlockTags.PICKAXE_MINEABLE);return result;
            }
        });
        BOW=item("primordial_bow",new BowItem(settings().maxDamage(5200)){
            @Override protected void shoot(LivingEntity shooter,ProjectileEntity projectile,int index,float speed,float divergence,float yaw,LivingEntity target){
                super.shoot(shooter,projectile,index,speed*1.6f,divergence*0.25f,yaw,target);
                if(projectile instanceof PersistentProjectileEntity arrow){
                    arrow.setDamage(arrow.getDamage()+4);
                    if(shooter.getWorld() instanceof ServerWorld world){
                        Vec3d velocity=arrow.getVelocity(),direction=velocity.normalize();
                        HostileEntity nearest=null;double best=32*32;
                        for(HostileEntity mob:world.getEntitiesByClass(HostileEntity.class,shooter.getBoundingBox().expand(32),LivingEntity::isAlive)){
                            Vec3d delta=mob.getEyePos().subtract(projectile.getPos());double dist=delta.lengthSquared();
                            if(dist<best&&direction.dotProduct(delta.normalize())>0.985&&shooter.canSee(mob)){best=dist;nearest=mob;}
                        }
                        if(nearest!=null)arrow.setVelocity(direction.lerp(nearest.getEyePos().subtract(projectile.getPos()).normalize(),0.45).normalize().multiply(velocity.length()));
                    }
                }
            }
            @Override public boolean canRepair(ItemStack stack,ItemStack ingredient){return ingredient.isOf(INGOT)||super.canRepair(stack,ingredient);}
        });
        SHIELD=item("primordial_shield",new ShieldItem(settings().maxDamage(5200)){
            @Override public boolean canRepair(ItemStack stack,ItemStack ingredient){return ingredient.isOf(INGOT)||super.canRepair(stack,ingredient);}
            @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity player,Hand hand){
                if(player.isSneaking()&&!player.getItemCooldownManager().isCoolingDown(this)&&world instanceof ServerWorld server){
                    pulse(server,player,5,5);player.getItemCooldownManager().set(this,100);
                    player.getStackInHand(hand).damage(4,player,LivingEntity.getSlotForHand(hand));
                    return TypedActionResult.success(player.getStackInHand(hand));
                }
                return super.use(world,player,hand);
            }
        });
        for(int i=0;i<4;i++)item(new String[]{"primordial_eye","primordial_wing","primordial_heart","primordial_echo"}[i],new Relic(i));
        Block PRIMORDIAL_BONE=Registry.register(Registries.BLOCK,id("primordial_bone"),new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4,12).requiresTool().luminance(s->0)));
        item("primordial_bone",new BlockItem(PRIMORDIAL_BONE,settings()));
        Block CRACKED_PRIMORDIAL_BONE=Registry.register(Registries.BLOCK,id("cracked_primordial_bone"),new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4,12).requiresTool().luminance(s->0)));
        item("cracked_primordial_bone",new BlockItem(CRACKED_PRIMORDIAL_BONE,settings()));
        Block GILDED_PRIMORDIAL_BONE=Registry.register(Registries.BLOCK,id("gilded_primordial_bone"),new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4,12).requiresTool().luminance(s->0)));
        item("gilded_primordial_bone",new BlockItem(GILDED_PRIMORDIAL_BONE,settings()));
        Block PRIMORDIAL_ALTAR=Registry.register(Registries.BLOCK,id("primordial_altar"),new Block(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4,12).requiresTool().luminance(s->15)));
        item("primordial_altar",new BlockItem(PRIMORDIAL_ALTAR,settings()));
        Block PRIMORDIAL_TROPHY=Registry.register(Registries.BLOCK,id("primordial_trophy"),new PrimordialTrophyBlock(AbstractBlock.Settings.copy(Blocks.END_STONE).strength(4,12).requiresTool().nonOpaque().luminance(s->5)));
        item("primordial_trophy",new BlockItem(PRIMORDIAL_TROPHY,settings()));
    }
    private static void mineArea(ItemStack stack,World world,BlockState initial,BlockPos pos,LivingEntity miner,TagKey<Block> tag){
        if(!(miner instanceof ServerPlayerEntity player)||!(world instanceof ServerWorld server)||!player.isSneaking()||EXTRA_MINING.get()||!initial.isIn(tag)||stack.isEmpty())return;
        Direction.Axis axis=Direction.getFacing(player.getRotationVec(1).x,player.getRotationVec(1).y,player.getRotationVec(1).z).getAxis();
        EXTRA_MINING.set(true);
        try{
            for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
                if(a==0&&b==0)continue;
                BlockPos at=axis==Direction.Axis.Y?pos.add(a,0,b):axis==Direction.Axis.X?pos.add(0,a,b):pos.add(a,b,0);
                if(!server.isChunkLoaded(at)||!server.canPlayerModifyAt(player,at)||stack.isEmpty())continue;
                BlockState state=server.getBlockState(at);
                float hardness=state.getHardness(server,at);
                if(state.isIn(tag)&&!state.hasBlockEntity()&&hardness>=0&&hardness<=initial.getHardness(server,pos)*3+2&&stack.isSuitableFor(state))player.interactionManager.tryBreakBlock(at);
            }
        }finally{EXTRA_MINING.remove();}
    }
    private static void sweep(LivingEntity attacker,LivingEntity target,double radius,float damage){
        if(!(attacker.getWorld() instanceof ServerWorld world))return;
        for(HostileEntity mob:world.getEntitiesByClass(HostileEntity.class,target.getBoundingBox().expand(radius),e->e.isAlive()&&e!=target&&e!=attacker))
            if(mob.squaredDistanceTo(target)<=radius*radius)mob.damage(world.getDamageSources().mobAttack(attacker),damage);
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK,target.getX(),target.getY()+0.8,target.getZ(),8,1,0.3,1,0);
    }
    private static void pulse(ServerWorld world,PlayerEntity player,double radius,float damage){
        for(HostileEntity mob:world.getEntitiesByClass(HostileEntity.class,player.getBoundingBox().expand(radius),LivingEntity::isAlive)){
            if(mob.squaredDistanceTo(player)>radius*radius)continue;
            Vec3d dir=mob.getPos().subtract(player.getPos()).normalize();
            mob.damage(world.getDamageSources().magic(),damage);mob.addVelocity(dir.x*1.5,0.45,dir.z*1.5);
        }
        world.spawnParticles(ParticleTypes.END_ROD,player.getX(),player.getY()+0.7,player.getZ(),60,2,0.5,2,0.08);
        player.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL,0.8f,1.4f);
    }
    private static final class Relic extends Item{
        private final int kind;
        Relic(int kind){super(settings().maxCount(1));this.kind=kind;}
        @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity player,Hand hand){
            ItemStack stack=player.getStackInHand(hand);
            if(player.getItemCooldownManager().isCoolingDown(this))return TypedActionResult.fail(stack);
            if(world instanceof ServerWorld server){
                if(kind==0){
                    if(!world.getRegistryKey().equals(World.END))return TypedActionResult.fail(stack);
                    TagKey<Structure> tag=TagKey.of(RegistryKeys.STRUCTURE,id("exploration_targets"));
                    BlockPos found=server.locateStructure(tag,player.getBlockPos(),48,false);
                    player.sendMessage(found==null?Text.translatable("message.mega_end.eye_none"):Text.translatable("message.mega_end.eye_found",found.getX(),found.getZ()),false);
                }else if(kind==1){
                    Vec3d direction=player.getRotationVec(1);
                    player.addVelocity(direction.x*1.8,Math.max(0.35,direction.y*1.6),direction.z*1.8);
                    player.velocityModified=true;
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,160,0));
                }else if(kind==2){
                    player.heal(12);
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,400,2));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE,400,2));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION,200,1));
                }else pulse(server,player,9,16);
                player.getItemCooldownManager().set(this,new int[]{1200,160,1800,300}[kind]);
                server.spawnParticles(ParticleTypes.REVERSE_PORTAL,player.getX(),player.getY()+1,player.getZ(),40,0.6,0.8,0.6,0.05);
            }
            return TypedActionResult.success(stack,world.isClient);
        }
    }
}
