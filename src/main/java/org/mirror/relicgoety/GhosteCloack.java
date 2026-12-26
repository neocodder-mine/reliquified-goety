package org.mirror.relicgoety;

import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

final class GhosteCloack {
    private static final String BACK = "back";

    private GhosteCloack() {}

    static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0
                || event.getSource().getEntity() == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var ability = ReliquifiedGoety.GHOSTE_CLOACK.get().equippedAbility(player, BACK).orElse(null);
        if (ability == null) {
            return;
        }

        long interval = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, GhosteCloackItem.HIT_INTERVAL)), 5, 15);
        int hits = player.getData(ReliquifiedGoety.CLOAK_HITS) + 1;
        if (hits < interval) {
            player.setData(ReliquifiedGoety.CLOAK_HITS, hits);
            return;
        }
        player.removeData(ReliquifiedGoety.CLOAK_HITS);
        float reduction = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, GhosteCloackItem.REDUCTION)), 10, 50);
        float damage = event.getNewDamage();
        event.setNewDamage(damage * (1 - reduction / 100));
        if (ability.getRankModifierData(GhosteCloackItem.RESIDUAL_ENERGY).isEnabled()) {
            SEHelper.increaseSouls(player, Math.clamp(Math.round(damage * reduction / 200), 1, 10));
        }
        ResearchRelicItem.awardExperience(ability, 16);
        player.serverLevel().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1,
                player.getZ(), 12, 0.35, 0.5, 0.35, 0.02);
    }

    static void onCurioChange(CurioChangeEvent event) {
        var cloak = ReliquifiedGoety.GHOSTE_CLOACK.get();
        if (event.getEntity() instanceof ServerPlayer player && BACK.equals(event.getIdentifier())
                && event.getFrom().is(cloak) && !event.getTo().is(cloak)) {
            player.removeData(ReliquifiedGoety.CLOAK_HITS);
        }
    }
}
