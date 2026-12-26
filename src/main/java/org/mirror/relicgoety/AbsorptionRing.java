package org.mirror.relicgoety;

import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.events.spell.GoetyEventFactory;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.TotemFinder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class AbsorptionRing {
    private static final double SHOCKWAVE_RADIUS = 5;

    record State(int hits, double charge) {
        static final State EMPTY = new State(0, 0);
        static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.intRange(0, 4).fieldOf("hits").forGetter(State::hits),
                Codec.doubleRange(0, 1).fieldOf("charge").forGetter(State::charge)
        ).apply(instance, State::new));
    }

    private AbsorptionRing() {}

    static State state(ItemStack stack) {
        return stack.getOrDefault(ReliquifiedGoety.ABSORPTION_CHARGE.get(), State.EMPTY);
    }

    private static void setState(ItemStack stack, State state) {
        stack.set(ReliquifiedGoety.ABSORPTION_CHARGE.get(), state);
    }

    private static ItemStack stack(AbilityData ability) {
        return ability.getAbilitiesData().getRelicData().getStack();
    }

    private static int stat(AbilityData ability, String id) {
        return (int) Math.round(ResearchRelicItem.statValue(ability, id));
    }

    private static boolean roll(ServerPlayer player, AbilityData ability, String chance) {
        return player.getRandom().nextInt(100) < stat(ability, chance);
    }

    private static AbilityData equipped(ServerPlayer player) {
        return ReliquifiedGoety.ABSORPTION_RING.get().equippedAbility(player, "ring").orElse(null);
    }

    public static void gainKillSouls(ServerPlayer player, int amount, Operation<Void> gain) {
        var ability = equipped(player);
        if (ability == null || amount <= 0 || !roll(player, ability, AbsorptionRingItem.LOOT_CHANCE)) {
            gain.call(player, amount);
            return;
        }

        int before = SEHelper.getSoulAmountInt(player);
        gain.call(player, amount);
        int earned = SEHelper.getSoulAmountInt(player) - before;
        int bonus = earned > 0 ? gainSouls(player, earned) : 0;
        float healed = 0;
        if (ability.getRankModifierData(AbsorptionRingItem.SATURATION).isEnabled()
                && soulSpace(player) == 0 && (SEHelper.getSEActive(player) || !TotemFinder.FindTotem(player).isEmpty())) {
            int excess = (earned > 0 ? earned : amount) - bonus;
            long now = player.serverLevel().getGameTime();
            if (excess >= 10 && now >= player.getData(ReliquifiedGoety.SATURATION_READY_AT)) {
                float health = player.getHealth();
                player.heal(Math.min(4, excess / 10));
                healed = Math.max(0, player.getHealth() - health);
                if (healed > 0) {
                    player.setData(ReliquifiedGoety.SATURATION_READY_AT, now + 200);
                }
            }
        }
        if (bonus > 0 || healed > 0) {
            reward(player, ability, bonus, healed);
        }
    }

    public static boolean attack(ServerPlayer player, LivingEntity target, DamageSource source, float damage,
                                 Operation<Boolean> hurt) {
        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) {
            var torment = readyTorment(player);
            if (torment != null && canHit(player, target)) {
                var ring = stack(torment);
                setState(ring, new State(state(ring).hits(), 0));
                boolean hit = hurt.call(target, source, (float) stat(torment, AbsorptionRingItem.DAMAGE));
                if (hit) {
                    knockBack(player, target, 1.2);
                    release(player, torment, target, !target.isAlive());
                } else {
                    setState(ring, new State(state(ring).hits(), 1));
                }
                return hit;
            }
            return hurt.call(target, source, damage);
        }

        var ability = equipped(player);
        if (ability == null || !isMeleeTool(weapon) || !canHit(player, target)) {
            return hurt.call(target, source, damage);
        }
        float health = target.getHealth();
        float absorption = target.getAbsorptionAmount();
        boolean hit = hurt.call(target, source, damage);
        if (hit && (target.getHealth() < health || target.getAbsorptionAmount() < absorption)) {
            absorbHit(player, target, ability);
        }
        return hit;
    }

    private static boolean isMeleeTool(ItemStack stack) {
        return stack.getItem() instanceof TieredItem || stack.getItem() instanceof ShearsItem
                || stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()
                        .stream().anyMatch(modifier -> modifier.attribute().equals(Attributes.ATTACK_DAMAGE)
                                && modifier.slot().test(EquipmentSlot.MAINHAND));
    }

    private static void absorbHit(ServerPlayer player, LivingEntity target, AbilityData ability) {
        boolean fifth = false;
        if (ability.getRankModifierData(AbsorptionRingItem.FIFTH_STRIKE).isEnabled()) {
            var ring = stack(ability);
            var state = state(ring);
            int hits = (state.hits() + 1) % 5;
            fifth = hits == 0;
            setState(ring, new State(hits, state.charge()));
        }

        if (target instanceof ServerPlayer victim && SEHelper.getSoulAmountInt(victim) > 0) {
            int amount = roll(player, ability, AbsorptionRingItem.STEAL_CHANCE)
                    ? stat(ability, AbsorptionRingItem.STEAL_AMOUNT) : 0;
            int stolen = steal(player, victim, fifth ? Math.max(15, amount) : amount);
            if (stolen > 0) {
                reward(player, ability, stolen, 0);
            }
            return;
        }

        int amount = target instanceof Player && roll(player, ability, AbsorptionRingItem.LEECH_CHANCE)
                ? stat(ability, AbsorptionRingItem.LEECH_HEALING) : 0;
        int healing = fifth ? Math.max(1, amount) : amount;
        if (healing > 0) {
            float before = player.getHealth();
            player.heal(healing);
            float healed = player.getHealth() - before;
            if (healed > 0) {
                reward(player, ability, 0, healed);
            }
        }
    }

    private static int steal(ServerPlayer attacker, ServerPlayer victim, int amount) {
        int take = Math.min(amount, Math.min(SEHelper.getSoulAmountInt(victim), soulSpace(attacker)));
        if (take <= 0) {
            return 0;
        }
        int allowedLoss = Math.min(take, GoetyEventFactory.onSoulEnergyLoss(victim, take));
        if (allowedLoss <= 0) {
            return 0;
        }
        int allowedGain = GoetyEventFactory.onSoulEnergyGain(attacker, allowedLoss);
        int moved = Math.min(Math.min(allowedLoss, allowedGain),
                Math.min(SEHelper.getSoulAmountInt(victim), soulSpace(attacker)));
        if (moved <= 0) {
            return 0;
        }
        changeSoulBalance(victim, -moved);
        changeSoulBalance(attacker, moved);
        return moved;
    }

    private static void changeSoulBalance(ServerPlayer player, int delta) {
        // Transfer the same amount on both sides after Goety has approved the gain and loss.
        if (SEHelper.getSEActive(player)) {
            SEHelper.setSESouls(player, SEHelper.getSESouls(player) + delta);
            SEHelper.sendSEUpdatePacket(player);
        } else {
            var totem = TotemFinder.FindTotem(player);
            ITotem.setSoulsamount(totem, ITotem.currentSouls(totem) + delta);
        }
        SEHelper.sendSoulChange(player, delta);
    }

    private static int soulSpace(ServerPlayer player) {
        if (SEHelper.getSEActive(player)) {
            return MainConfig.MaxArcaSouls.get() - SEHelper.getSESouls(player);
        }
        var totem = TotemFinder.FindTotem(player);
        return totem.isEmpty() ? 0 : ITotem.maximumSouls(totem) - ITotem.currentSouls(totem);
    }

    private static int gainSouls(ServerPlayer player, int amount) {
        int gain = Math.min(amount, soulSpace(player));
        if (gain <= 0) {
            return 0;
        }
        int before = SEHelper.getSoulAmountInt(player);
        SEHelper.increaseSouls(player, gain);
        return Math.max(0, SEHelper.getSoulAmountInt(player) - before);
    }

    private static void reward(ServerPlayer player, AbilityData absorption, int souls, float health) {
        ResearchRelicItem.awardExperience(absorption, 3);
        var torment = absorption.getAbilitiesData().getAbilityData(AbsorptionRingItem.TORMENT);
        // Disabling Torment prevents release but preserves charging.
        if (!torment.isUnlocked()) {
            return;
        }

        var ring = stack(absorption);
        var state = state(ring);
        if (state.charge() >= 1) {
            return;
        }
        double progress = state.charge()
                + souls / (double) Math.max(1, stat(torment, AbsorptionRingItem.SOUL_THRESHOLD))
                + health / (double) Math.max(1, stat(torment, AbsorptionRingItem.HEALTH_THRESHOLD));
        double charge = progress >= 1 - 1.0E-9 ? 1 : progress;
        setState(ring, new State(state.hits(), charge));
        player.displayClientMessage(Component.translatable("item.relicgoety.absorption_ring.charge",
                (int) Math.floor(charge * 100)), true);
        if (charge == 1) {
            player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.65F, 1.1F);
        }
    }

    static void shockwave(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !player.isShiftKeyDown() || !event.getItemStack().isEmpty() || event.getFace() != Direction.UP
                || event.getPos().getY() >= player.getY()) {
            return;
        }
        var torment = readyTorment(player);
        if (torment == null || !torment.getRankModifierData(AbsorptionRingItem.SHOCKWAVE).isEnabled()) {
            return;
        }

        var ring = stack(torment);
        setState(ring, new State(state(ring).hits(), 0));
        boolean killed = false;
        boolean hit = false;
        var source = player.damageSources().playerAttack(player);
        var targets = player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SHOCKWAVE_RADIUS),
                target -> player.distanceToSqr(target) <= SHOCKWAVE_RADIUS * SHOCKWAVE_RADIUS
                        && canHit(player, target) && player.hasLineOfSight(target));
        for (var target : targets) {
            if (target.hurt(source, 3)) {
                knockBack(player, target, 0.5);
                killed |= !target.isAlive();
                hit = true;
            }
        }
        if (!hit) {
            setState(ring, new State(state(ring).hits(), 1));
            return;
        }

        release(player, torment, player, killed);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static AbilityData readyTorment(ServerPlayer player) {
        var torment = ReliquifiedGoety.ABSORPTION_RING.get()
                .equippedAbility(player, "ring", AbsorptionRingItem.TORMENT).orElse(null);
        return torment != null && state(stack(torment)).charge() >= 1
                ? torment : null;
    }

    private static boolean canHit(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive()) {
            return false;
        }
        if (target instanceof Player other) {
            return !other.isCreative() && !other.isSpectator() && player.canHarmPlayer(other)
                    && player.level().getGameRules().getBoolean(ReliquifiedGoety.ABSORPTION_RING_PVP);
        }
        return !SEHelper.isAlly(player, target);
    }

    private static void knockBack(ServerPlayer player, LivingEntity target, double strength) {
        target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
    }

    private static void release(ServerPlayer player, AbilityData ability, LivingEntity center, boolean killed) {
        if (ability.getRankModifierData(AbsorptionRingItem.LINGERING_PAIN).isEnabled()) {
            var ring = stack(ability);
            var current = state(ring);
            double retained = killed ? 0.30 : 0.15;
            setState(ring, new State(current.hits(), Math.min(1, current.charge() + retained)));
        }
        ability.getAbilitiesData().getRelicData().getLevelingData()
                .addExperience(AbsorptionRingItem.TORMENT, AbsorptionRingItem.RELEASE, 8);
        player.displayClientMessage(Component.translatable("item.relicgoety.absorption_ring.charge",
                (int) Math.floor(state(stack(ability)).charge() * 100)), true);
        var level = player.serverLevel();
        level.playSound(null, center.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1, 0.8F);
        level.sendParticles(ParticleTypes.SOUL, center.getX(), center.getY(0.5), center.getZ(), 15, 0.5, 0.3, 0.5, 0.04);
    }
}
