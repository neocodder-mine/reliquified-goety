package org.mirror.relicgoety;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

final class GhosteCloack {
    private static final String BACK = "back";

    private GhosteCloack() {}

    static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0
                || event.getSource().getEntity() == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var ability = ReliquifiedGoety.GHOSTE_CLOACK.get().equippedAbility(player, BACK).orElse(null);
        if (ability == null) {
            return;
        }

        long interval = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, GhosteCloackItem.HIT_INTERVAL)), 5, 15);
        int hits = ReliquifiedGoety.CLOAK_HITS.get(player) + 1;
        if (hits < interval) {
            ReliquifiedGoety.CLOAK_HITS.set(player, hits);
            return;
        }
        ReliquifiedGoety.CLOAK_HITS.remove(player);
        float reduction = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, GhosteCloackItem.REDUCTION)), 10, 50);
        event.setAmount(event.getAmount() * (1 - reduction / 100));
        ResearchRelicItem.awardExperience(ability, 16);
        player.serverLevel().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1,
                player.getZ(), 12, 0.35, 0.5, 0.35, 0.02);
    }

    static void onCurioChange(CurioChangeEvent event) {
        var cloak = ReliquifiedGoety.GHOSTE_CLOACK.get();
        if (event.getEntity() instanceof ServerPlayer player && BACK.equals(event.getIdentifier())
                && event.getFrom().is(cloak) && !event.getTo().is(cloak)) {
            ReliquifiedGoety.CLOAK_HITS.remove(player);
        }
    }
}
