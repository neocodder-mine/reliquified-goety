package org.mirror.relicgoety;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

final class ThrownCorruptedSeeds extends ThrowableItemProjectile {
    private static final int MAX_FLIGHT_TICKS = 20 * 10;
    private static final String SPREADS = "relicgoety:remaining_spreads";
    private static final String IMMUNITY = "relicgoety:protected_seed_thrower";
    private boolean wilting;
    private boolean contagion;
    private int cloudDuration;
    private int flightTicks;
    private UUID thrower;
    private boolean protectThrower;

    ThrownCorruptedSeeds(EntityType<? extends ThrownCorruptedSeeds> type, Level level) {
        super(type, level);
    }

    ThrownCorruptedSeeds(Level level, Player owner, ItemStack stack, int cloudDuration,
                         boolean wilting, boolean contagion, boolean protectThrower) {
        super(ReliquifiedGoety.THROWN_SEEDS.get(), owner, level);
        setItem(stack);
        this.cloudDuration = cloudDuration;
        this.wilting = wilting;
        this.contagion = contagion;
        this.protectThrower = protectThrower;
        thrower = owner.getUUID();
    }

    @Override
    protected Item getDefaultItem() {
        return ReliquifiedGoety.CORRUPTED_SEEDS.get();
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level
                && (++flightTicks >= MAX_FLIGHT_TICKS || getY() < level.getMinBuildHeight() - 8)) {
            returnPouch(level, findThrower(level), getItem().copy());
            return;
        }
        super.tick();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel level) || isRemoved()) {
            return;
        }

        ServerPlayer owner = findThrower(level);
        ItemStack pouch = getItem().copy();
        var pos = hit.getLocation();
        var cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
        var data = cloud.getPersistentData();
        if (protectThrower && thrower != null) {
            data.putUUID(IMMUNITY, thrower);
        }
        if (wilting) {
            data.putBoolean("relicgoety:wilting", true);
        }
        if (contagion) {
            data.putInt(SPREADS, 3);
        }
        if (owner != null && owner.level() == level) {
            cloud.setOwner(owner);
        }
        cloud.setPotionContents(new PotionContents(Potions.POISON));
        cloud.setRadius(3);
        cloud.setWaitTime(0);
        cloud.setDuration(cloudDuration);
        if (level.addFreshEntity(cloud) && owner != null) {
            var item = ReliquifiedGoety.CORRUPTED_SEEDS.get();
            ResearchRelicItem.awardExperience(item.ability(owner, pouch), 12);
        }
        returnPouch(level, owner, pouch);
    }

    static void onDeath(LivingDeathEvent event) {
        var victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || !victim.hasEffect(MobEffects.POISON)) {
            return;
        }
        for (var cloud : level.getEntitiesOfClass(AreaEffectCloud.class, victim.getBoundingBox())) {
            var data = cloud.getPersistentData();
            int left = data.getInt(SPREADS);
            if (left <= 0 || cloud.position().subtract(victim.position()).horizontalDistanceSqr()
                    > cloud.getRadius() * cloud.getRadius()) {
                continue;
            }

            var child = new AreaEffectCloud(level, victim.getX(), victim.getY(), victim.getZ());
            child.setOwner(cloud.getOwner());
            child.setPotionContents(new PotionContents(Potions.POISON));
            child.setRadius(2);
            child.setWaitTime(0);
            child.setDuration(100);
            if (data.hasUUID(IMMUNITY)) {
                child.getPersistentData().putUUID(IMMUNITY, data.getUUID(IMMUNITY));
            }
            child.getPersistentData().putBoolean("relicgoety:wilting", data.getBoolean("relicgoety:wilting"));
            if (level.addFreshEntity(child)) {
                data.putInt(SPREADS, left - 1);
            }
        }
    }

    private ServerPlayer findThrower(ServerLevel level) {
        return thrower == null ? null : level.getServer().getPlayerList().getPlayer(thrower);
    }

    private void returnPouch(ServerLevel level, ServerPlayer owner, ItemStack pouch) {
        if (owner != null && owner.isAlive()) {
            owner.getInventory().placeItemBackInInventory(pouch);
        } else {
            if (getY() < level.getMinBuildHeight()) {
                setPos(getX(), level.getMinBuildHeight() + 1, getZ());
            }
            spawnAtLocation(pouch);
        }
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CloudDuration", cloudDuration);
        tag.putInt("FlightTicks", flightTicks);
        tag.putBoolean("Wilting", wilting);
        tag.putBoolean("Contagion", contagion);
        tag.putBoolean("ProtectThrower", protectThrower);
        if (thrower != null) {
            tag.putUUID("Thrower", thrower);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        cloudDuration = tag.getInt("CloudDuration");
        flightTicks = tag.getInt("FlightTicks");
        wilting = tag.getBoolean("Wilting");
        contagion = tag.getBoolean("Contagion");
        protectThrower = tag.getBoolean("ProtectThrower");
        thrower = tag.hasUUID("Thrower") ? tag.getUUID("Thrower") : null;
    }
}
