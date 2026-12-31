package org.mirror.relicgoety;

import com.Polarice3.Goety.utils.SEHelper;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class ScalkMask {
    private ScalkMask() {}

    static void setInput(ServerPlayer player, boolean held) {
        if (!held) {
            var state = player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_STATE);
            if (state != null) {
                state.heldUntil = 0;
                state.charge = null;
                state.needsRelease = false;
            }
            clearCast(player);
            return;
        }
        if (player.isAlive() && !player.isSpectator()
                && ReliquifiedGoety.SCALK_MASK.get().equippedAbility(player, "head").isPresent()) {
            player.getData(ReliquifiedGoety.SCALK_MASK_STATE).heldUntil = player.serverLevel().getGameTime() + 30;
        }
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var state = player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_STATE);
        if (state == null) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (state.heldUntil <= now || !player.isShiftKeyDown() || !player.isAlive() || player.isSpectator()) {
            state.charge = null;
            state.needsRelease = false;
            clearCast(player);
            return;
        }
        var mask = ReliquifiedGoety.SCALK_MASK.get();
        var ability = mask.equippedAbility(player, "head").orElse(null);
        if (ability == null || player.getCooldowns().isOnCooldown(mask)) {
            state.charge = null;
            clearCast(player);
            return;
        }
        if (state.needsRelease) {
            return;
        }
        var stack = ability.getAbilitiesData().getRelicData().getStack();
        if (state.charge == null) {
            int cost = stat(ability, ScalkMaskItem.SOUL_COST, 16, 32);
            if (!SEHelper.getSoulsAmount(player, cost)) {
                player.displayClientMessage(Component.translatable("item.relicgoety.scalk_mask.no_souls", cost), true);
                state.needsRelease = true;
                return;
            }
            int preparation = stat(ability, ScalkMaskItem.PREPARATION, 3, 6) * 20;
            state.charge = new Charge(stack, now + preparation,
                    stat(ability, ScalkMaskItem.DAMAGE, 4, 10), stat(ability, ScalkMaskItem.RANGE, 8, 15),
                    cost, stat(ability, ScalkMaskItem.COOLDOWN, 2, 6) * 20,
                    ability.getRankModifierData(ScalkMaskItem.PIERCING_SOUND).isEnabled(),
                    ability.getRankModifierData(ScalkMaskItem.FOURFOLD).isEnabled());
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE,
                    SoundSource.PLAYERS, 1, 1);
        }
        var charge = state.charge;
        if (charge.stack != stack) {
            state.charge = null;
            clearCast(player);
            return;
        }
        if (now < charge.readyAt) {
            if (!ability.getRankModifierData(ScalkMaskItem.ECHOLOCATION).isEnabled()) {
                clearCast(player);
            } else if (player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_CAST) == null || player.tickCount % 3 == 0) {
                updateEcho(player, charge.range);
            }
            if (player.tickCount % 5 == 0) {
                player.displayClientMessage(Component.translatable("item.relicgoety.scalk_mask.charging",
                        (charge.readyAt - now + 19) / 20), true);
                player.serverLevel().sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY(0.8),
                        player.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
            }
            return;
        }
        state.charge = null;
        state.needsRelease = true;
        if (!SEHelper.getSoulsAmount(player, charge.cost)) {
            clearCast(player);
            player.displayClientMessage(Component.translatable("item.relicgoety.scalk_mask.no_souls", charge.cost), true);
            return;
        }

        SEHelper.decreaseSoulsNoDiscount(player, charge.cost);
        clearCast(player);
        player.getCooldowns().addCooldown(mask, charge.cooldown);
        var forward = player.getLookAngle();
        Vec3[] directions = charge.fourfold
                ? new Vec3[]{forward, Vec3.directionFromRotation(0, player.getYRot() + 90),
                        Vec3.directionFromRotation(0, player.getYRot() - 90), forward.scale(-1)}
                : new Vec3[]{forward};
        Set<UUID> hit = new HashSet<>();
        for (var direction : directions) {
            strike(player, direction, charge, hit);
        }
        if (!hit.isEmpty()) {
            ResearchRelicItem.awardExperience(ability, 12);
        }
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 3, 1);
        player.displayClientMessage(Component.empty(), true);
    }

    private static void updateEcho(ServerPlayer player, int range) {
        var targets = new HashSet<Integer>();
        var area = player.getBoundingBox().inflate(range);
        for (var mob : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.distanceToSqr(player) <= range * range && ResearchRelicItem.hostileTo(player, entity))) {
            targets.add(mob.getId());
        }
        var previous = player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_CAST);
        if (previous == null || !targets.equals(previous.targets())) {
            player.setData(ReliquifiedGoety.SCALK_MASK_CAST, new ScalkMaskCast(targets));
        }
    }

    private static void clearCast(ServerPlayer player) {
        if (player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_CAST) != null) {
            player.removeData(ReliquifiedGoety.SCALK_MASK_CAST);
        }
    }

    private static int stat(AbilityData ability, String name, int min, int max) {
        return Math.clamp(Math.round(ResearchRelicItem.statValue(ability, name)), min, max);
    }

    private static void strike(ServerPlayer player, Vec3 direction, Charge charge, Set<UUID> hit) {
        var level = player.serverLevel();
        var origin = player.getEyePosition();
        var end = origin.add(direction.scale(charge.range));
        var bounds = player.getBoundingBox().expandTowards(direction.scale(charge.range)).inflate(1);
        for (int step = 1; step <= charge.range; step++) {
            var pos = origin.add(direction.scale(step));
            level.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }
        LivingEntity first = null;
        for (int i = 0; i < (charge.piercing ? 2 : 1); i++) {
            var previous = first;
            var result = ProjectileUtil.getEntityHitResult(player, origin, end, bounds,
                    entity -> entity != previous && entity instanceof LivingEntity living && living.isAlive()
                            && !living.isSpectator() && !SEHelper.isAlly(player, living), charge.range * charge.range);
            if (result == null || !(result.getEntity() instanceof LivingEntity target)) break;
            first = target;
            if (hit.contains(target.getUUID())) continue;
            float damage = i == 0 ? charge.damage : charge.damage * 0.5F;
            if (target.hurt(player.damageSources().sonicBoom(player), damage)) {
                hit.add(target.getUUID());
                double resistance = 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                target.push(direction.x * 2.5 * resistance, direction.y * 0.5 * resistance,
                        direction.z * 2.5 * resistance);
            }
        }
    }

    static final class State {
        long heldUntil;
        Charge charge;
        boolean needsRelease;
    }

    private record Charge(ItemStack stack, long readyAt, int damage, int range, int cost, int cooldown,
                          boolean piercing, boolean fourfold) {}
}
