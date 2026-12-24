package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

final class CompulsionPearlItem extends ResearchRelicItem {
    static final String TARGET_LIMIT = "target_limit";
    static final String AREA_DURATION = "area_duration";
    static final String SINGLE_DURATION = "single_duration";
    static final String GRACE = "grace";
    static final String PEACEFUL = "peaceful";
    static final String STRENGTH = "strength";

    @Override
    StatData createStatTemplate() {
        return stat(TARGET_LIMIT, 3, 4, 15);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(AREA_DURATION, 15, 20, 60))
                .stat(stat(SINGLE_DURATION, 25, 30, 90));
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, Player player, net.minecraft.world.InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return net.minecraft.world.InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            var tag = stack.getOrCreateTag();
            int mask = tag.contains("relicgoety_targets") ? tag.getInt("relicgoety_targets") : 3;
            mask = mask % 15 + 1;
            tag.putInt("relicgoety_targets", mask);
            var message = net.minecraft.network.chat.Component.empty();
            for (int bit = 0; bit < 4; bit++) {
                if ((mask & (1 << bit)) != 0) {
                    message.append(net.minecraft.network.chat.Component.translatable("relicgoety.targets." + bit)).append(" ");
                }
            }
            player.displayClientMessage(message, true);
        }
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.isSecondaryUseActive() || context.getClickedFace() != Direction.UP || context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return context.getPlayer() instanceof ServerPlayer player
                && CompulsionPearl.cast(player, context.getItemInHand(), context.getClickLocation(), null)
                ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        if (!(player instanceof ServerPlayer server) || !(target instanceof Mob mob)) {
            return false;
        }
        CompulsionPearl.cast(server, stack, mob.position(), mob);
        return true;
    }
}
