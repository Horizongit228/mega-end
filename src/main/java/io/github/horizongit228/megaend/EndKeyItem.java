package io.github.horizongit228.megaend;

import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public final class EndKeyItem extends Item {
    public EndKeyItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.getRegistryKey().equals(World.OVERWORLD)) {
            if (!world.isClient()) user.sendMessage(Text.translatable("message.mega_end.overworld_only"), true);
            return TypedActionResult.fail(stack);
        }
        if (world.isClient()) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld) || !(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.fail(stack);
        }
        if (player.hasVehicle() || player.hasPassengers() || player.isSleeping()) {
            player.sendMessage(Text.translatable("message.mega_end.dismount"), true);
            return TypedActionResult.fail(stack);
        }
        EndPortalBlock portal = (EndPortalBlock) Blocks.END_PORTAL;
        TeleportTarget target = portal.createTeleportTarget(serverWorld, player, player.getBlockPos());
        if (target == null) {
            player.sendMessage(Text.translatable("message.mega_end.unavailable"), true);
            return TypedActionResult.fail(stack);
        }
        if (player.teleportTo(target) == null) return TypedActionResult.fail(stack);
        if (!player.getAbilities().creativeMode) stack.decrement(1);
        player.getItemCooldownManager().set(this, 40);
        return TypedActionResult.success(stack, false);
    }
}
