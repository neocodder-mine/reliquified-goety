package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

final class CorruptedSeeds extends ResearchRelicItem {
    private static final int COOLDOWN = 30 * 20;
    private static final String THROWER_IMMUNITY = "thrower_immunity";

    @Override
    StatData createStatTemplate() {
        return stat("duration", 7, 9, 15);
    }

    static void preventCuriosEquip(CurioEquipEvent event) {
        if (event.getStack().is(ReliquifiedGoety.CORRUPTED_SEEDS.get())) {
            event.setResult(Event.Result.DENY);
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
        if (!ability.available()) {
            return InteractionResultHolder.fail(stack);
        }
        var thrown = new ThrownCorruptedSeeds(level, player, stack, (int) value(ability) * 20,
                ability.hasPoints(35));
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
