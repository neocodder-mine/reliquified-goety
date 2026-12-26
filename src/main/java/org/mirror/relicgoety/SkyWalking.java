package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SkyWalking {
    private static final int COOLDOWN = 100;
    private static final int JUMP_COST = 3 * 20;
    private static final int JUMP_COOLDOWN = 5 * 20;
    private int remaining;
    private int cooldown;
    private boolean armed;
    private boolean descending;

    private long nextJump;
    private boolean jumpHeld;
    private boolean rising;

    public static void tick(LivingEntity entity, boolean jumping) {
        if (!(entity instanceof Player player)) {
            return;
        }
        var boots = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get();
        var ability = boots.equippedAbility(player, "feet", BootsOfSwiftnessItem.SKY_WALK).orElse(null);
        if (ability == null && !player.hasData(ReliquifiedGoety.SKY_WALKING)) {
            return;
        }
        var state = player.getData(ReliquifiedGoety.SKY_WALKING);
        boolean pressed = jumping && !state.jumpHeld;
        state.jumpHeld = jumping;
        if (state.remaining == 0) state.rising = false;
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
            if (pressed && player.isLocalPlayer() && state.jump(player, ability)) {
                PacketDistributor.sendToServer(SkyStep.INSTANCE);
            }
            if (state.remaining > 0 && --state.remaining == 0) {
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

    static void requestJump(Player player) {
        var state = player.getExistingDataOrNull(ReliquifiedGoety.SKY_WALKING);
        if (state == null || state.remaining < JUMP_COST) return;
        ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get().equippedAbility(player, "feet", BootsOfSwiftnessItem.SKY_WALK)
                .ifPresent(ability -> state.jump(player, ability));
    }

    private boolean jump(Player player, AbilityData ability) {
        long now = player.level().getGameTime();
        if (now < nextJump || remaining < JUMP_COST || player.onGround() || !player.isAlive() || player.isPassenger()
                || player.getAbilities().flying || player.isFallFlying() || player.isSpectator() || player.isSleeping()
                || player.isInWater() || player.isInLava() || player.onClimbable() || GhostForm.active(player)
                || !ability.getRankModifierData(BootsOfSwiftnessItem.SKY_STEP).isEnabled()) {
            return false;
        }
        nextJump = now + JUMP_COOLDOWN;
        remaining -= JUMP_COST;
        if (remaining == 0) {
            cooldown = COOLDOWN;
            descending = true;
        }
        player.jumpFromGround();
        rising = true;
        return true;
    }

    public static double verticalSpeed(LivingEntity entity, double speed) {
        var state = entity.getData(ReliquifiedGoety.SKY_WALKING);
        if (state.rising && speed > 0) return speed;
        state.rising = false;
        return entity.isShiftKeyDown() ? -0.12 : 0;
    }

    public static boolean active(LivingEntity entity) {
        return entity instanceof Player && entity.hasData(ReliquifiedGoety.SKY_WALKING)
                && entity.getData(ReliquifiedGoety.SKY_WALKING).remaining > 0;
    }

    public static boolean isSteppingOff(LivingEntity entity) {
        return entity instanceof Player && entity.hasData(ReliquifiedGoety.SKY_WALKING)
                && entity.getData(ReliquifiedGoety.SKY_WALKING).armed;
    }

    public static boolean slowFalling(LivingEntity entity) {
        return entity instanceof Player && entity.hasData(ReliquifiedGoety.SKY_WALKING)
                && entity.getData(ReliquifiedGoety.SKY_WALKING).descending;
    }
}
