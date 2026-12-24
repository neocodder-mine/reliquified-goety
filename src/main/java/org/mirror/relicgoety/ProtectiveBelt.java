package org.mirror.relicgoety;

import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.config.SpellConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public final class ProtectiveBelt {
    private static final int SHIELD_TIME = 60 * 60 * 20;

    record State(boolean active, long readyAt, int cooldown) {
        static final State EMPTY = new State(false, 0, 120 * 20);
        static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.fieldOf("active").forGetter(State::active),
                Codec.LONG.fieldOf("ready_at").forGetter(State::readyAt),
                Codec.INT.fieldOf("cooldown").forGetter(State::cooldown)
        ).apply(instance, State::new));
    }

    private ProtectiveBelt() {}

    static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        var type = ReliquifiedGoety.PROTECTIVE_BELT_STATE;
        var state = type.peek(player);
        var belt = ReliquifiedGoety.PROTECTIVE_BELT.get();
        if (state != null && state.active()) {
            if (!player.isAlive() || player.isSpectator() || belt.equippedAbility(player, "belt").isEmpty()) {
                beginRecovery(player, state);
                MiscCapHelper.setShields(player, 0);
                MiscCapHelper.setShieldTime(player, 0);
            } else if (MiscCapHelper.getShields(player) <= 0) {
                beginRecovery(player, state);
            } else if (MiscCapHelper.getShieldTime(player) < 60 * 20) {
                // Refresh only our own pool: Goety normally expires shields on a timer.
                MiscCapHelper.setShieldTime(player, SHIELD_TIME);
            }
            return;
        }
        if (!player.isAlive() || player.isSpectator() || player.tickCount % 20 != 0
                || (state != null && player.serverLevel().getGameTime() < state.readyAt())) {
            return;
        }
        var ability = belt.equippedAbility(player, "belt").orElse(null);
        if (ability == null || MiscCapHelper.getShields(player) > 0) {
            return;
        }
        int shields = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, ProtectiveBeltItem.SHIELDS)), 3, 8);
        int cooldown = net.minecraft.util.Mth.clamp((int) Math.round(ResearchRelicItem.statValue(ability, ProtectiveBeltItem.COOLDOWN)), 90, 120) * 20;
        MiscCapHelper.setShields(player, shields);
        MiscCapHelper.setShieldTime(player, SHIELD_TIME);
        MiscCapHelper.setShieldCool(player, 0);
        type.set(player, new State(true, 0, cooldown));
        player.level().playSound(null, player.blockPosition(), ModSounds.SHIELD_UP.get(), SoundSource.PLAYERS, 1, 1);
    }

    public static void onShieldsReplaced(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            var state = ReliquifiedGoety.PROTECTIVE_BELT_STATE.peek(player);
            if (state != null && state.active()) {
                beginRecovery(player, state);
            }
        }
    }

    public static void onShieldBroken(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        var state = ReliquifiedGoety.PROTECTIVE_BELT_STATE.peek(player);
        if (state == null || !state.active()) {
            return;
        }
        var ability = ReliquifiedGoety.PROTECTIVE_BELT.get().equippedAbility(player, "belt").orElse(null);
        if (ability != null) {
            ResearchRelicItem.awardExperience(ability, 3);
            if (ability.hasPoints(7)
                    && source.getEntity() instanceof LivingEntity
                    && !source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_FALL)) {
                SEHelper.increaseSouls(player, 3);
            }
            if (MiscCapHelper.getShields(player) <= 0
                    && ability.hasPoints(35)) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3 * 20, 0), player);
            }
        }
        if (MiscCapHelper.getShields(player) <= 0) {
            beginRecovery(player, state);
        }
    }

    public static int extraShieldBreaks(LivingAttackEvent event, int original) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return original;
        }
        var state = ReliquifiedGoety.PROTECTIVE_BELT_STATE.peek(player);
        if (state == null || !state.active()) {
            return original;
        }
        var ability = ReliquifiedGoety.PROTECTIVE_BELT.get().equippedAbility(player, "belt").orElse(null);
        double threshold = SpellConfig.BulwarkShieldBreakExtra.get();
        return ability != null && ability.hasPoints(21)
                && threshold > 0 ? Mth.floor(event.getAmount() / (threshold + 5)) : original;
    }

    private static void beginRecovery(ServerPlayer player, State state) {
        ReliquifiedGoety.PROTECTIVE_BELT_STATE.set(player,
                new State(false, player.serverLevel().getGameTime() + state.cooldown(), state.cooldown()));
    }
}
