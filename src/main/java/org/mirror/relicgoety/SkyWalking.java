package org.mirror.relicgoety;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class SkyWalking {
    private static final int COOLDOWN = 100;
    private int remaining;
    private int cooldown;
    private boolean armed;
    private boolean descending;

    public static void tick(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return;
        }
        var boots = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get();
        var ability = boots.equippedAbility(player, "feet", BootsOfSwiftnessItem.SKY_WALK).orElse(null);
        if (ability == null && !ReliquifiedGoety.SKY_WALKING.has(player)) {
            return;
        }
        var state = ReliquifiedGoety.SKY_WALKING.get(player);
        if (state.cooldown > 0) {
            state.cooldown--;
        }
        if (ability == null || player.getAbilities().flying || player.isSpectator()
                || player.isPassenger() || player.isFallFlying() || player.isInWater()
                || player.isInLava() || player.onClimbable() || player.isSleeping()) {
            if (state.remaining > 0) {
                state.cooldown = COOLDOWN;
            }
            state.remaining = 0;
            state.armed = false;
            state.descending = false;
            return;
        }
        boolean supported = player.onGround() || player.level().getBlockCollisions(player,
                player.getBoundingBox().move(0, -1.0E-5, 0)).iterator().hasNext();
        if (supported && player.getDeltaMovement().y <= 0) {
            if (state.remaining > 0) {
                state.cooldown = COOLDOWN;
            }
            state.remaining = 0;
            state.descending = false;
            state.armed = state.cooldown == 0;
            return;
        }
        if (state.remaining > 0) {
            if (--state.remaining == 0) {
                state.cooldown = COOLDOWN;
                state.descending = true;
            }
        } else if (state.armed) {
            state.armed = false;
            if (player.getDeltaMovement().y <= 0) {
                state.remaining = (int) Math.round(ResearchRelicItem.statValue(ability, BootsOfSwiftnessItem.DURATION)) * 20;
            }
        }
    }

    public static boolean active(LivingEntity entity) {
        return entity instanceof Player && ReliquifiedGoety.SKY_WALKING.has(entity)
                && ReliquifiedGoety.SKY_WALKING.get(entity).remaining > 0;
    }

    public static boolean isSteppingOff(LivingEntity entity) {
        return entity instanceof Player && ReliquifiedGoety.SKY_WALKING.has(entity)
                && ReliquifiedGoety.SKY_WALKING.get(entity).armed;
    }

    public static boolean slowFalling(LivingEntity entity) {
        return entity instanceof Player && ReliquifiedGoety.SKY_WALKING.has(entity)
                && ReliquifiedGoety.SKY_WALKING.get(entity).descending;
    }
}
