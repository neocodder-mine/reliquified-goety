package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingOption;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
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
    int maxRank() {
        return 10;
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(TARGET_LIMIT, 3, 4, 15);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility().activeContainers(RelicsRelicContainers.HANDS.get())
                .research(ResearchTemplate.builder()
                        .star(0, 15, 7).star(1, 4, 19).star(2, 11, 27).star(3, 1, 27)
                        .star(4, 21, 15).star(5, 10, 14).star(6, 16, 19)
                        .link(0, 5).link(5, 6).link(6, 4).link(5, 1).link(1, 2).link(2, 3)
                        .build())
                .stat(stat(AREA_DURATION, 15, 20, 60))
                .stat(stat(SINGLE_DURATION, 25, 30, 90))
                .rankModifier(1, GRACE)
                .rankModifier(5, PEACEFUL)
                .rankModifier(10, STRENGTH)
                .targeting(AbilityTargetingTemplate.builder(SelectorType.HARMFUL)
                        .option(AbilityTargetingOption.HOSTILE_MOBS)
                        .option(AbilityTargetingOption.NEUTRAL_MOBS)
                        .option(AbilityTargetingOption.PEACEFUL_MOBS)
                        .option(AbilityTargetingOption.OTHER_TEAM_PLAYERS)
                        .build());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP || context.getPlayer() == null) {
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
