package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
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
        return stat(DAMAGE, 4, 5, 8);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .research(ResearchTemplate.builder()
                        .star(0, 20, 6).star(1, 15, 3).star(2, 9, 4).star(3, 5, 10)
                        .star(4, 4, 16).star(5, 9, 19).star(6, 15, 21).star(7, 16, 25)
                        .star(8, 10, 28)
                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(4, 5).link(5, 6)
                        .link(6, 7).link(7, 8)
                        .build())
                .activeContainers(RelicsRelicContainers.HANDS.get())
                .stat(stat(RANGE, 4, 5, 8))
                .stat(stat(COOLDOWN, 30, 28, 20).toBuilder()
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
