package org.mirror.relicgoety;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.SEHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.mirror.relicgoety.ResearchRelicItem.Ability;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;

final class CompulsionPearl {
    private static final double CAST_RADIUS = 8;
    private static final double TARGET_RADIUS = 12;
    private static final int COOLDOWN = 30 * 20;
    private static final int GRACE_PERIOD = 10 * 20;
    private static final int HOSTILE = 1;
    private static final int NEUTRAL = 2;
    private static final int PEACEFUL = 4;
    private static final int PLAYERS = 8;
    private static final java.util.UUID STRENGTH_ID = java.util.UUID.nameUUIDFromBytes(
            "relicgoety:compulsion_strength".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    record Control(UUID caster, long endsAt, long safeUntil, int targets, boolean strength) {
        static final Control EMPTY = new Control(new UUID(0, 0), 0, 0, 0, false);
        static final Codec<Control> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("caster").forGetter(Control::caster),
                Codec.LONG.fieldOf("ends_at").forGetter(Control::endsAt),
                Codec.LONG.fieldOf("safe_until").forGetter(Control::safeUntil),
                Codec.intRange(0, 15).fieldOf("targets").forGetter(Control::targets),
                Codec.BOOL.fieldOf("strength").forGetter(Control::strength)
        ).apply(instance, Control::new));
    }

    private CompulsionPearl() {}

    static boolean cast(ServerPlayer player, ItemStack stack, Vec3 origin, Mob single) {
        var level = player.serverLevel();
        long now = now(level);
        long readyAt = ReliquifiedGoety.COMPULSION_READY_AT.get(player);
        if (!player.isAlive() || player.isSpectator() || readyAt > now) {
            return false;
        }

        var pearl = ReliquifiedGoety.COMPULSION_PEARL.get();
        var ability = pearl.ability(player, stack);
        if (!ability.available()) {
            return false;
        }

        boolean peaceful = ability.hasPoints(21);
        List<Mob> targets;
        if (single != null) {
            if (!canConvert(single, player, peaceful, now)) {
                return false;
            }
            targets = List.of(single);
        } else {
            var nearby = level.getEntitiesOfClass(Mob.class, new AABB(origin, origin).inflate(CAST_RADIUS),
                    mob -> mob.distanceToSqr(origin) <= CAST_RADIUS * CAST_RADIUS && canConvert(mob, player, peaceful, now));
            int limit = net.minecraft.util.Mth.clamp(stat(ability, CompulsionPearlItem.TARGET_LIMIT), 3, 15);
            nearby.sort(Comparator.comparingDouble(mob -> mob.distanceToSqr(origin)));
            targets = nearby.subList(0, Math.min(limit, nearby.size()));
        }
        if (targets.isEmpty()) {
            return false;
        }

        int seconds = single == null
                ? net.minecraft.util.Mth.clamp(stat(ability, CompulsionPearlItem.AREA_DURATION), 15, 60)
                : net.minecraft.util.Mth.clamp(stat(ability, CompulsionPearlItem.SINGLE_DURATION), 25, 90);
        int duration = seconds * 20;
        boolean grace = ability.hasPoints(7);
        boolean strength = ability.hasPoints(35);
        var control = new Control(player.getUUID(), now + duration, now + duration + (grace ? GRACE_PERIOD : 0),
                targetMask(ability), strength);
        // Mark the whole group before retargeting so newly compelled mobs are already allies.
        for (var mob : targets) {
            ReliquifiedGoety.COMPULSION.set(mob, control);
        }
        for (var mob : targets) {
            installGoals(mob, control);
            chooseTarget(mob, player, control, now);
            level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY(0.6), mob.getZ(), 8, 0.2, 0.28, 0.2, 0.03);
        }

        int cooldown = duration + COOLDOWN;
        ReliquifiedGoety.COMPULSION_READY_AT.set(player, now + cooldown);
        player.getCooldowns().addCooldown(pearl, cooldown);
        level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.9F, 0.9F);
        ResearchRelicItem.awardExperience(ability, 12 * targets.size());
        return true;
    }

    private static int stat(Ability ability, String id) {
        return (int) Math.round(ResearchRelicItem.statValue(ability, id));
    }

    private static int targetMask(Ability ability) {
        return ability.stack().getOrCreateTag().contains("relicgoety_targets")
                ? ability.stack().getTag().getInt("relicgoety_targets") : HOSTILE | NEUTRAL;
    }

    private static boolean canConvert(Mob mob, ServerPlayer caster, boolean peaceful, long now) {
        if (!mob.isAlive() || mob.isNoAi() || mob.getMaxHealth() > 75
                || mob.getType().is(Tags.EntityTypes.BOSSES) || mob.getType().is(ModTags.EntityTypes.MINI_BOSSES)
                || hasOwner(mob) || caster.isAlliedTo(mob) || SEHelper.isAlly(caster, mob)) {
            return false;
        }
        var existing = control(mob);
        return (existing == null || existing.safeUntil() <= now)
                && (mob instanceof Enemy || peaceful && mob instanceof PathfinderMob);
    }

    private static boolean hasOwner(Mob mob) {
        return (mob instanceof IOwned servant && servant.getOwnerId() != null)
                || (mob instanceof OwnableEntity pet && pet.getOwnerUUID() != null);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        restoreCooldown(event.getEntity());
    }

    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        restoreCooldown(event.getEntity());
    }

    private static void restoreCooldown(Player entity) {
        if (entity instanceof ServerPlayer player) {
            long left = ReliquifiedGoety.COMPULSION_READY_AT.get(player)
                    - now(player.serverLevel());
            if (left > 0) {
                player.getCooldowns().addCooldown(ReliquifiedGoety.COMPULSION_PEARL.get(), (int) left);
            }
        }
    }

    static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Mob mob && event.getLevel() instanceof ServerLevel level) {
            var control = control(mob);
            if (control != null && control.endsAt() > now(level)) {
                installGoals(mob, control);
            }
        }
    }

    static void onTick(LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) {
            return;
        }
        var control = control(mob);
        if (control == null) {
            return;
        }

        long now = now(level);
        if (control.endsAt() == 0) {
            if (now >= control.safeUntil()) {
                ReliquifiedGoety.COMPULSION.remove(mob);
            }
            return;
        }
        var caster = owner(level, control);
        if (now >= control.endsAt() || caster == null) {
            finish(mob, control, now);
        } else if ((mob.tickCount + mob.getId()) % 10 == 0) {
            var target = mob.getTarget();
            if (target == null || mob.distanceToSqr(target) > TARGET_RADIUS * TARGET_RADIUS
                    || !canAttack(mob, caster, target, control, now)) {
                chooseTarget(mob, caster, control, now);
            }
        }
    }

    static void onTarget(LivingChangeTargetEvent event) {
        var target = event.getNewTarget();
        if (target != null && event.getEntity() instanceof Mob mob && mob.level() instanceof ServerLevel level
                && protectedTarget(mob, level, target)) {
            event.setCanceled(true);
        }
    }

    static void onDamage(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof Mob mob && mob.level() instanceof ServerLevel level
                && protectedTarget(mob, level, event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static boolean protectedTarget(Mob mob, ServerLevel level, LivingEntity target) {
        var control = control(mob);
        if (control == null) {
            return false;
        }
        long now = now(level);
        if (now < control.endsAt()) {
            var caster = owner(level, control);
            return caster == null || !canAttack(mob, caster, target, control, now);
        }
        return now < control.safeUntil() && target.getUUID().equals(control.caster());
    }

    private static void chooseTarget(Mob mob, ServerPlayer caster, Control control, long now) {
        var candidates = mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(TARGET_RADIUS),
                target -> mob.distanceToSqr(target) <= TARGET_RADIUS * TARGET_RADIUS
                        && canAttack(mob, caster, target, control, now));
        var target = candidates.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
        setTarget(mob, target);
    }

    private static boolean canAttack(Mob mob, ServerPlayer caster, LivingEntity target, Control control, long now) {
        if (target == mob || target == caster || !target.isAlive() || SEHelper.isAlly(caster, target)) {
            return false;
        }
        if (target instanceof Player player) {
            return (control.targets() & PLAYERS) != 0 && !player.isCreative() && !player.isSpectator()
                    && caster.canHarmPlayer(player) && !caster.isAlliedTo(player);
        }
        if (!(target instanceof Mob other) || hasOwner(other) || caster.isAlliedTo(other)) {
            return false;
        }
        var otherControl = control(other);
        if (otherControl != null && otherControl.endsAt() > now && otherControl.caster().equals(control.caster())) {
            return false;
        }
        int category = other instanceof Enemy ? HOSTILE : other instanceof NeutralMob ? NEUTRAL : PEACEFUL;
        return (control.targets() & category) != 0;
    }

    private static void setTarget(Mob mob, LivingEntity target) {
        mob.setTarget(target);
        var brain = mob.getBrain();
        if (brain.checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
            if (target == null) {
                brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            } else if (mob.getTarget() == target || mob.getTarget() == null) {
                brain.setMemory(MemoryModuleType.ATTACK_TARGET, target);
            }
        }
    }

    private static void installGoals(Mob mob, Control control) {
        if (!(mob instanceof Enemy) && mob instanceof PathfinderMob pathfinder) {
            removeMeleeGoal(mob);
            mob.goalSelector.addGoal(1, new CompelledMeleeGoal(pathfinder, control.strength()));
        }
        var attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            if (control.strength()) {
                attack.removeModifier(STRENGTH_ID);
                attack.addTransientModifier(new AttributeModifier(STRENGTH_ID, "relicgoety:compulsion_strength", 3,
                        AttributeModifier.Operation.ADDITION));
            } else {
                attack.removeModifier(STRENGTH_ID);
            }
        }
    }

    private static void removeMeleeGoal(Mob mob) {
        var goals = new ArrayList<CompelledMeleeGoal>();
        for (var entry : mob.goalSelector.getAvailableGoals()) {
            if (entry.getGoal() instanceof CompelledMeleeGoal goal) {
                goals.add(goal);
            }
        }
        goals.forEach(mob.goalSelector::removeGoal);
    }

    private static void finish(Mob mob, Control control, long now) {
        long safeUntil = control.safeUntil();
        if (now < control.endsAt() && safeUntil > control.endsAt()) {
            safeUntil = now + GRACE_PERIOD;
        }
        if (safeUntil > now) {
            ReliquifiedGoety.COMPULSION.set(mob, new Control(control.caster(), 0, safeUntil, 0, false));
        } else {
            ReliquifiedGoety.COMPULSION.remove(mob);
        }
        removeMeleeGoal(mob);
        if (control.strength()) {
            var attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.removeModifier(STRENGTH_ID);
            }
        }
        setTarget(mob, null);
    }

    private static Control control(Mob mob) {
        return ReliquifiedGoety.COMPULSION.peek(mob);
    }

    private static long now(ServerLevel level) {
        return level.getServer().overworld().getGameTime();
    }

    private static ServerPlayer owner(ServerLevel level, Control control) {
        var caster = level.getServer().getPlayerList().getPlayer(control.caster());
        return caster != null && caster.serverLevel() == level && caster.isAlive() && !caster.isSpectator()
                ? caster : null;
    }

    private static final class CompelledMeleeGoal extends MeleeAttackGoal {
        private final PathfinderMob attacker;
        private final boolean strength;

        CompelledMeleeGoal(PathfinderMob attacker, boolean strength) {
            super(attacker, 1.15, true);
            this.attacker = attacker;
            this.strength = strength;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distance) {
            if (attacker.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                super.checkAndPerformAttack(target, distance);
            } else if (distance <= getAttackReachSqr(target) && isTimeToAttack()) {
                resetAttackCooldown();
                attacker.swing(InteractionHand.MAIN_HAND);
                target.hurt(attacker.damageSources().mobAttack(attacker), strength ? 5 : 2);
            }
        }
    }
}
