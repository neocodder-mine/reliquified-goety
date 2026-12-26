package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class GhostForm extends MobEffect {
    private static final float TRIGGER_HEALTH = 6;
    private static final int COOLDOWN = 30 * 20;
    private static final double ASCENT_LIMIT = 25;
    private static final int EXIT_SEARCH_RADIUS = 32;

    static final class State {
        ResourceKey<Level> dimension;
        double ceiling;
        boolean appliedPhysics;
    }

    GhostForm() {
        super(MobEffectCategory.BENEFICIAL, 0xB5A8EA);
    }

    public static boolean active(Player player) {
        return player.hasEffect(ReliquifiedGoety.GHOST_FORM);
    }

    public static boolean insideBlocks(Player player) {
        return player.level().getBlockCollisions(player, player.getBoundingBox().deflate(1.0E-5))
                .iterator().hasNext();
    }

    public static Vec3 movement(Player player, Vec3 motion, boolean jumping) {
        var state = player.getData(ReliquifiedGoety.GHOST_STATE);
        if (state.dimension != player.level().dimension()) {
            state.dimension = player.level().dimension();
            state.ceiling = player.getY() + ASCENT_LIMIT;
        }
        double rise = jumping ? Math.clamp(state.ceiling - player.getY(), 0, 0.22) : 0;
        return new Vec3(motion.x, rise, motion.z);
    }

    private static Optional<AbilityData> equippedBreath(ServerPlayer player) {
        return ReliquifiedGoety.GHOSTE_CLOACK.get()
                .equippedAbility(player, "back", GhosteCloackItem.BREATH);
    }

    static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0
                || player.getHealth() <= 0 || player.getHealth() > TRIGGER_HEALTH
                || player.getHealth() + event.getNewDamage() <= TRIGGER_HEALTH || active(player)) {
            return;
        }
        var cloak = ReliquifiedGoety.GHOSTE_CLOACK.get();
        if (player.getCooldowns().isOnCooldown(cloak)) {
            return;
        }
        equippedBreath(player).ifPresent(ability -> {
                    int duration = (int) Math.round(ResearchRelicItem.statValue(ability, "duration")) * 20;
                    var state = player.getData(ReliquifiedGoety.GHOST_STATE);
                    state.dimension = player.level().dimension();
                    state.ceiling = player.getY() + ASCENT_LIMIT;
                    player.stopRiding();
                    if (player.addEffect(new MobEffectInstance(ReliquifiedGoety.GHOST_FORM, duration, 0, false, false, false))) {
                        spawnSouls(player, 14);
                        if (ability.getRankModifierData(GhosteCloackItem.GRAVE_CHILL).isEnabled()) {
                            chillNearbyEnemies(player);
                        }
                    }
                    player.noPhysics = true;
                    state.appliedPhysics = true;
                    for (Mob mob : player.serverLevel().getEntitiesOfClass(Mob.class,
                            player.getBoundingBox().inflate(128), mob -> mob.getTarget() == player)) {
                        mob.setTarget(null);
                    }
                });
    }

    private static void chillNearbyEnemies(ServerPlayer player) {
        for (var mob : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(5),
                mob -> mob.distanceToSqr(player) <= 25 && ResearchRelicItem.hostileTo(player, mob))) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100), player);
        }
    }

    static void onTargetChange(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player player && active(player)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && active(player) && insideBlocks(player)) {
            event.setCanceled(true);
        }
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (active(player)) {
            var state = player.getData(ReliquifiedGoety.GHOST_STATE);
            if (player instanceof ServerPlayer server && (state.dimension != player.level().dimension()
                    || equippedBreath(server).isEmpty())) {
                if (server.removeEffect(ReliquifiedGoety.GHOST_FORM)) {
                    finish(server);
                }
                return;
            }
            player.noPhysics = true;
            state.appliedPhysics = true;
            player.resetFallDistance();
            if (player instanceof ServerPlayer server) {
                if (player.getY() > state.ceiling) {
                    server.connection.teleport(player.getX(), state.ceiling, player.getZ(), player.getYRot(), player.getXRot());
                }
                if ((player.tickCount + player.getId()) % 5 == 0) {
                    spawnSouls(server, 2);
                }
            }
            return;
        }
        if (player.hasData(ReliquifiedGoety.GHOST_STATE)) {
            if (player instanceof ServerPlayer server) {
                finish(server);
            } else if (player.removeData(ReliquifiedGoety.GHOST_STATE).appliedPhysics) {
                player.noPhysics = player.isSpectator();
            }
        }
    }

    private static void spawnSouls(ServerPlayer player, int count) {
        double spread = player.getBbWidth() * 0.5;
        player.serverLevel().sendParticles(ParticleTypes.SOUL, player.getX(), player.getY(0.5), player.getZ(),
                count, spread, player.getBbHeight() * 0.28, spread, 0.025);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && active(player)
                && player.removeEffect(ReliquifiedGoety.GHOST_FORM)) {
            finish(player);
        }
    }

    private static void finish(ServerPlayer player) {
        var state = player.removeData(ReliquifiedGoety.GHOST_STATE);
        if (state != null && state.appliedPhysics) {
            player.noPhysics = player.isSpectator();
        }
        if (player.isAlive() && insideBlocks(player)) {
            var exit = findExit(player);
            player.connection.teleport(exit.x, exit.y, exit.z, player.getYRot(), player.getXRot());
            player.resetFallDistance();
        }
        player.getCooldowns().addCooldown(ReliquifiedGoety.GHOSTE_CLOACK.get(), COOLDOWN);
    }

    private static Vec3 findExit(ServerPlayer player) {
        var level = player.serverLevel();
        var origin = player.position();
        var standing = player.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.ZERO);
        double halfHeight = standing.getYsize() / 2;
        var center = origin.add(0, halfHeight, 0);
        for (int radius = 1; radius <= 4; radius *= 2) {
            var search = Shapes.create(new AABB(center, center).inflate(radius));
            var free = level.findFreePosition(player, search, center,
                    standing.getXsize(), standing.getYsize(), standing.getZsize()).orElse(null);
            if (free != null && free.distanceToSqr(center) <= radius * radius) {
                var feet = free.add(0, -halfHeight, 0);
                if (fits(player, standing, feet)) {
                    return feet;
                }
            }
        }

        // shortcut: use block centers beyond the local collision search, expand if distant exits need exact placement
        var block = player.blockPosition();
        Vec3 closest = null;
        double distance = EXIT_SEARCH_RADIUS * EXIT_SEARCH_RADIUS;
        for (var pos : BlockPos.withinManhattan(block, EXIT_SEARCH_RADIUS, EXIT_SEARCH_RADIUS, EXIT_SEARCH_RADIUS)) {
            var feet = Vec3.atBottomCenterOf(pos);
            double distanceToFeet = origin.distanceToSqr(feet);
            if (distanceToFeet < distance && fits(player, standing, feet)) {
                closest = feet;
                distance = distanceToFeet;
            }
        }
        if (closest != null) {
            return closest;
        }

        // A solid region can extend past the search radius. Find the nearest opening in this column.
        int top = Math.max(block.getY(), level.getMaxBuildHeight() + 1);
        closest = new Vec3(origin.x, top, origin.z);
        distance = origin.distanceToSqr(closest);
        for (int y = level.getMinBuildHeight(); y < top; y++) {
            var feet = new Vec3(origin.x, y, origin.z);
            double distanceToFeet = origin.distanceToSqr(feet);
            if (distanceToFeet < distance && !level.getBlockCollisions(player, standing.move(feet)).iterator().hasNext()) {
                closest = feet;
                distance = distanceToFeet;
            }
        }
        return closest;
    }

    private static boolean fits(ServerPlayer player, AABB standing, Vec3 feet) {
        var level = player.serverLevel();
        var box = standing.move(feet);
        return feet.y >= level.getMinBuildHeight() && level.isLoaded(BlockPos.containing(feet))
                && level.getWorldBorder().isWithinBounds(box)
                && !level.getBlockCollisions(player, box.deflate(1.0E-5)).iterator().hasNext();
    }
}
