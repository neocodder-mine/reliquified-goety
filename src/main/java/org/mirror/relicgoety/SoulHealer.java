package org.mirror.relicgoety;

import com.Polarice3.Goety.utils.SEHelper;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class SoulHealer {
    private static final int CHECK_INTERVAL = 20;
    private static final int COOLDOWN = 40 * 20;
    private static final int SOUL_COST = 100;

    private SoulHealer() {}

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || (player.tickCount + player.getId()) % CHECK_INTERVAL != 0) {
            return;
        }

        float previousHealth = player.getHealth();
        if (previousHealth > player.getMaxHealth() * 0.5F) {
            return;
        }

        var healer = ReliquifiedGoety.SOUL_HEALER.get();
        var cooldowns = player.getCooldowns();
        if (cooldowns.isOnCooldown(healer)) {
            return;
        }
        var ability = healer.equippedAbility(player, "necklace").orElse(null);
        if (ability == null) {
            return;
        }
        int cost = Math.min(SOUL_COST, SEHelper.getSoulAmountInt(player));
        if (cost < 25 || (cost < SOUL_COST && !ability.getRankModifierData(SoulHealerItem.LAST_HOPE).isEnabled())) {
            return;
        }
        float healing = Math.round(ResearchRelicItem.statValue(ability, "healing")) * (cost / (float) SOUL_COST);
        float excess = healing - (player.getMaxHealth() - previousHealth);
        player.heal(healing);
        if (player.getHealth() <= previousHealth) {
            return;
        }

        SEHelper.decreaseSoulsNoDiscount(player, cost);
        if (ability.getRankModifierData(SoulHealerItem.CLEANSE).isEnabled()) {
            var effects = List.of(MobEffects.POISON, MobEffects.WITHER, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN)
                    .stream().filter(player::hasEffect).toList();
            if (!effects.isEmpty()) {
                player.removeEffect(effects.get(player.getRandom().nextInt(effects.size())));
            }
        }
        if (excess > 0 && player.getHealth() >= player.getMaxHealth()
                && ability.getRankModifierData(SoulHealerItem.OVERFLOW).isEnabled()) {
            float previous = player.getAbsorptionAmount();
            if (previous < 4) {
                // Vanilla can refill absorption even if an existing effect outlasts this one.
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 15 * 20));
                player.setAbsorptionAmount(Math.min(4, Math.min(player.getAbsorptionAmount(), previous + excess)));
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + player.getBbHeight(),
                player.getZ(), 4, 0.25, 0.2, 0.25, 0);
        cooldowns.addCooldown(healer, COOLDOWN);
        ResearchRelicItem.awardExperience(ability, 16);
    }
}
