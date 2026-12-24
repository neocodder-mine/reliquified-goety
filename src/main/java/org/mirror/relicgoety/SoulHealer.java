package org.mirror.relicgoety;

import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

final class SoulHealer {
    private static final int CHECK_INTERVAL = 20;
    private static final int COOLDOWN = 40 * 20;
    private static final int SOUL_COST = 100;

    private SoulHealer() {}

    static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || !player.isAlive()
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
        if (ability == null || !SEHelper.getSoulsAmount(player, SOUL_COST)) {
            return;
        }

        player.heal(Math.round(ResearchRelicItem.statValue(ability, "healing")));
        if (player.getHealth() <= previousHealth) {
            return;
        }

        SEHelper.decreaseSoulsNoDiscount(player, SOUL_COST);
        player.serverLevel().sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + player.getBbHeight(),
                player.getZ(), 4, 0.25, 0.2, 0.25, 0);
        cooldowns.addCooldown(healer, COOLDOWN);
        ResearchRelicItem.awardExperience(ability, 16);
    }
}
