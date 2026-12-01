package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.TriState;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

final class CorruptedSeeds extends ResearchRelicItem {
    private static final int COOLDOWN = 30 * 20;
    private static final String THROWER_IMMUNITY = "thrower_immunity";

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility().activeContainers(RelicsRelicContainers.HANDS.get()).rankModifier(5, THROWER_IMMUNITY);
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat("duration", 7, 9, 15);
    }

    static void preventCuriosEquip(CurioCanEquipEvent event) {
        if (event.getStack().is(ReliquifiedGoety.CORRUPTED_SEEDS.get())) {
            event.setEquipResult(TriState.FALSE);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        var ability = ability(player, stack);
        if (!ability.canPlayerUse(player)) {
            return InteractionResultHolder.fail(stack);
        }
        var thrown = new ThrownCorruptedSeeds(level, player, stack, (int) value(ability) * 20,
                ability.getRankModifierData(THROWER_IMMUNITY).isEnabled());
        thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 0.8F, 0.5F);
        if (!level.addFreshEntity(thrown)) {
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);
        return InteractionResultHolder.consume(stack);
    }
}
