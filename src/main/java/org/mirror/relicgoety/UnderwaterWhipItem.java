package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class UnderwaterWhipItem extends ResearchRelicItem {
    static final String DAMAGE = "damage";
    static final String RANGE = "range";
    static final String COOLDOWN = "cooldown";
    static final String CURRENT = "current";
    static final String SLOWING = "slowing";
    static final String RETURN_WAVE = "return_wave";

    @Override
    StatData createStatTemplate() {
        return stat(DAMAGE, 4, 4, 8);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(RANGE, 4, 4, 8))
                .stat(statBuilder(COOLDOWN, 30, 30, 20, 35)
                        .formatValue(value -> Math.round(value) / 20.0).build());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isAlive() || player.isSpectator() || !stack.is(this)
                || player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!(player instanceof ServerPlayer server)) {
            return InteractionResultHolder.success(stack);
        }
        var ability = ability(player, stack);
        if (!ability.available()) {
            return InteractionResultHolder.fail(stack);
        }
        boolean submerged = player.isUnderWater();
        float damage = net.minecraft.util.Mth.clamp(Math.round(statValue(ability, DAMAGE)), 4, 8);
        float range = net.minecraft.util.Mth.clamp(Math.round(statValue(ability, RANGE)), 4, 8);
        if (submerged && ability.hasPoints(7)) {
            range += 2;
        }
        var strike = new UnderwaterWhip.Strike(stack, damage, range,
                submerged && ability.hasPoints(21),
                submerged && ability.hasPoints(35));
        if (!UnderwaterWhip.spawn(server, hand, strike)) {
            return InteractionResultHolder.fail(stack);
        }
        int cooldown = (int) net.minecraft.util.Mth.clamp(Math.round(statValue(ability, COOLDOWN)), 20, 30);
        player.getCooldowns().addCooldown(this, cooldown);
        return InteractionResultHolder.consume(stack);
    }
}
