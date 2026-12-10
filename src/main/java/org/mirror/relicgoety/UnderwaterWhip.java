package org.mirror.relicgoety;

import com.Polarice3.Goety.common.entities.neutral.GulfTentacle;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ModDamageSource;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

final class UnderwaterWhip extends GulfTentacle {
    private final Set<UUID> hitTargets = new HashSet<>();
    private Strike strike;
    private boolean hit;
    private int repeatAt = -1;

    record Strike(ItemStack relic, float damage, float range, boolean slowing, boolean repeat) {}

    UnderwaterWhip(EntityType<? extends Owned> type, Level level) {
        super(type, level);
    }

    static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ReliquifiedGoety.WATER_WHIP.get(), GulfTentacle.setCustomAttributes().build());
    }

    static boolean spawn(ServerPlayer player, InteractionHand hand, Strike strike) {
        int offset = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT) ? 1 : -1;
        return spawn(player, offset, strike);
    }

    private static boolean spawn(ServerPlayer player, int offset, Strike strike) {
        var whip = new UnderwaterWhip(ReliquifiedGoety.WATER_WHIP.get(), player.serverLevel());
        whip.strike = strike;
        whip.setTrueOwner(player);
        whip.setOffset(offset);
        whip.setRot(player.getYRot(), player.getXRot());
        whip.setRange(strike.range());
        float angle = player.yBodyRot * Mth.DEG_TO_RAD;
        double x = Mth.sin(angle);
        double z = Mth.cos(angle);
        whip.setPos(player.getEyePosition().add(-z * offset * 0.5 - x,
                -0.45 - (player.isCrouching() ? 0.1875 : 0), -x * offset * 0.5 + z));
        if (!player.serverLevel().addFreshEntity(whip)) {
            return false;
        }
        whip.playSound(ModSounds.WHIP_SWING.get());
        return true;
    }

    @Override
    public void damageEntities(Set<LivingEntity> entities) {
        if (strike == null || !(getTrueOwner() instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator() || player.level() != level()) {
            return;
        }
        var source = ModDamageSource.indirectDrench(this, player);
        for (var target : entities) {
            if (hitTargets.contains(target.getUUID()) || !target.hurt(source, strike.damage())) {
                continue;
            }
            hitTargets.add(target.getUUID());
            level().playSound(null, target.getX(), target.getY(), target.getZ(), ModSounds.WHIP_HIT.get(),
                    getSoundSource(), 1, getVoicePitch());
            if (strike.slowing()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), player);
            }
            if (!hit) {
                hit = true;
                if (!strike.relic().isEmpty()) {
                    var item = ReliquifiedGoety.UNDERWATER_WHIP.get();
                    ResearchRelicItem.awardExperience(item.ability(player, strike.relic()), 3);
                }
                if (strike.repeat()) {
                    // The native wind-up takes another 8 ticks: the second hit follows about 10 ticks later.
                    repeatAt = life + 2;
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && repeatAt == life && getTrueOwner() instanceof ServerPlayer player
                && player.isAlive() && !player.isSpectator() && player.level() == level()) {
            repeatAt = -1;
            spawn(player, offset, new Strike(ItemStack.EMPTY, strike.damage() * 0.5F, strike.range(), strike.slowing(), false));
        }
    }
}
