package org.mirror.relicgoety;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import java.util.ArrayDeque;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class FlamingQuiver {
    // Allow the normal hurt cooldown from the first arrow to elapse.
    private static final int FOLLOW_UP_DELAY = 11;

    record FollowUp(ResourceKey<Level> dimension, long fireAt, Vec3 origin, Vec3 velocity) {}

    record ChargeState(int shotsUsed, long readyAt) {
        static final ChargeState EMPTY = new ChargeState(0, 0);
        static final Codec<ChargeState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("shots_used").forGetter(ChargeState::shotsUsed),
                Codec.LONG.fieldOf("ready_at").forGetter(ChargeState::readyAt)
        ).apply(instance, ChargeState::new));
    }

    private FlamingQuiver() {}

    static long shotsPerCharge(AbilityData ability) {
        return Math.round(ResearchRelicItem.statValue(ability, FlamingQuiverItem.SHOTS));
    }

    public static boolean spendShot(ServerPlayer player, AbstractArrow firstArrow, boolean crossbow) {
        var quiver = ReliquifiedGoety.FLAMING_QUIVER.get();
        var ability = quiver.equippedAbility(player, "back").orElse(null);
        if (ability == null || (crossbow && !ability.getRankModifierData(FlamingQuiverItem.CROSSBOW).isEnabled())) {
            return false;
        }

        var stack = ability.getAbilitiesData().getRelicData().getStack();
        var component = ReliquifiedGoety.QUIVER_CHARGE.get();
        var charge = stack.getOrDefault(component, ChargeState.EMPTY);
        long now = player.serverLevel().getGameTime();
        if (now < charge.readyAt()) {
            return false;
        }

        long shotsPerCharge = shotsPerCharge(ability);
        int used = charge.shotsUsed() + 1;
        if (used >= shotsPerCharge) {
            long seconds = Math.round(ResearchRelicItem.statValue(ability, FlamingQuiverItem.COOLDOWN));
            stack.set(component, new ChargeState(0, now + seconds * 20));
        } else {
            stack.set(component, new ChargeState(used, 0));
            if (shotsPerCharge - used == 1) {
                player.playNotifySound(SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.85F, 1.0F);
            }
        }
        ResearchRelicItem.awardExperience(ability, 3);
        if (ability.getRankModifierData(FlamingQuiverItem.DOUBLE_SHOT).isEnabled()) {
            var level = player.serverLevel();
            player.getData(ReliquifiedGoety.QUIVER_FOLLOW_UPS).addLast(new FollowUp(level.dimension(),
                    level.getGameTime() + FOLLOW_UP_DELAY, firstArrow.position(), firstArrow.getDeltaMovement()));
        }
        return true;
    }

    static void fireFollowUps(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !player.hasData(ReliquifiedGoety.QUIVER_FOLLOW_UPS)) {
            return;
        }

        var level = player.serverLevel();
        ArrayDeque<FollowUp> shots = player.getData(ReliquifiedGoety.QUIVER_FOLLOW_UPS);
        while (!shots.isEmpty()) {
            var shot = shots.getFirst();
            if (!player.isAlive() || !shot.dimension().equals(level.dimension())) {
                shots.removeFirst();
                continue;
            }
            if (level.getGameTime() < shot.fireAt()) {
                break;
            }
            shots.removeFirst();
            var arrow = new Arrow(level, player, Items.ARROW.getDefaultInstance(), null);
            Vec3 origin = shot.origin();
            Vec3 velocity = shot.velocity();
            arrow.setPos(origin.x, origin.y, origin.z);
            arrow.shoot(velocity.x, velocity.y, velocity.z, (float) velocity.length(), 0);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(arrow);
        }
        if (shots.isEmpty()) {
            player.removeData(ReliquifiedGoety.QUIVER_FOLLOW_UPS);
        }
    }
}
