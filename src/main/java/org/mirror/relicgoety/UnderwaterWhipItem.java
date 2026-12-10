package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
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
    public RelicTemplate constructDefaultRelicTemplate() {
        return super.constructDefaultRelicTemplate().toBuilder()
                .activeContainers(RelicsRelicContainers.HANDS.get())
                .build();
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(DAMAGE, 4, 4, 8);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility().activeContainers(RelicsRelicContainers.HANDS.get())
                .stat(stat(RANGE, 4, 4, 8))
                .stat(stat(COOLDOWN, 30, 30, 20).toBuilder()
                        .formatValue(value -> Math.round(value) / 20.0).build())
                .rankModifier(1, CURRENT)
                .rankModifier(3, SLOWING)
                .rankModifier(5, RETURN_WAVE);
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
        if (!ability.canPlayerUse(player)) {
            return InteractionResultHolder.fail(stack);
        }
        boolean submerged = player.isUnderWater();
        float damage = Math.clamp(Math.round(statValue(ability, DAMAGE)), 4, 8);
        float range = Math.clamp(Math.round(statValue(ability, RANGE)), 4, 8);
        if (submerged && ability.getRankModifierData(CURRENT).isEnabled()) {
            range += 2;
        }
        var strike = new UnderwaterWhip.Strike(stack, damage, range,
                submerged && ability.getRankModifierData(SLOWING).isEnabled(),
                submerged && ability.getRankModifierData(RETURN_WAVE).isEnabled());
        if (!UnderwaterWhip.spawn(server, hand, strike)) {
            return InteractionResultHolder.fail(stack);
        }
        int cooldown = (int) Math.clamp(Math.round(statValue(ability, COOLDOWN)), 20, 30);
        player.getCooldowns().addCooldown(this, cooldown);
        return InteractionResultHolder.consume(stack);
    }
}
