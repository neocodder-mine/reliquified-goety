package org.mirror.relicgoety;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SwiftnessBoots {
    private static final String FEET = "feet";
    private static final ResourceLocation SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "boots_of_swiftness");

    private SwiftnessBoots() {}

    static final class Evasion {
        double lastX, lastZ;
        int sprintTicks;
        long readyAt;
    }

    public static float speedFactor(Player player, float factor) {
        if (factor >= 1) return factor;
        var level = player.level();
        var block = level.getBlockState(player.blockPosition());
        if (block.getBlock().getSpeedFactor() == 1) {
            block = level.getBlockState(player.getBlockPosBelowThatAffectsMyMovement());
        }
        if (!block.is(Blocks.SOUL_SAND) && !block.is(Blocks.HONEY_BLOCK)) return factor;
        var ability = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get().equippedAbility(player, FEET).orElse(null);
        return ability != null && ability.getRankModifierData(BootsOfSwiftnessItem.LIGHT_STEP).isEnabled() ? 1 : factor;
    }

    static void dodge(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0
                || !(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == player
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var state = player.getExistingDataOrNull(ReliquifiedGoety.EVASION);
        if (state == null || state.sprintTicks < 100) return;
        state.sprintTicks = 0;
        var ability = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get().equippedAbility(player, FEET).orElse(null);
        if (ability != null && ability.getRankModifierData(BootsOfSwiftnessItem.EVASION).isEnabled()
                && player.getRandom().nextFloat() < 0.25F) {
            state.readyAt = player.level().getGameTime() + 300;
            event.setCanceled(true);
        }
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        var boots = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get();
        var ability = boots.equippedAbility(player, FEET).orElse(null);
        if (ability != null && ability.getRankModifierData(BootsOfSwiftnessItem.EVASION).isEnabled()) {
            var state = player.getData(ReliquifiedGoety.EVASION);
            if (state.sprintTicks < 100 && player.level().getGameTime() >= state.readyAt) {
                state.sprintTicks = player.isSprinting() && player.onGround() && !player.isPassenger()
                        && Math.hypot(player.getX() - state.lastX, player.getZ() - state.lastZ) > 0.01
                        ? state.sprintTicks + 1 : 0;
            }
            state.lastX = player.getX();
            state.lastZ = player.getZ();
        } else if (player.hasData(ReliquifiedGoety.EVASION)) {
            player.getData(ReliquifiedGoety.EVASION).sprintTicks = 0;
        }
        var applied = speed.getModifier(SPEED_ID);
        if (ability == null) {
            if (applied != null) {
                speed.removeModifier(SPEED_ID);
            }
            if (player.hasData(ReliquifiedGoety.BOOTS_LAST_POSITION)) {
                player.removeData(ReliquifiedGoety.BOOTS_LAST_POSITION);
            }
            return;
        }
        double bonus = Math.round(ResearchRelicItem.statValue(ability, BootsOfSwiftnessItem.SPEED)) / 100.0;
        if (applied == null || applied.amount() != bonus) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED_ID, bonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if ((player.tickCount + player.getId()) % 20 == 0) {
            var position = player.position();
            if (player.hasData(ReliquifiedGoety.BOOTS_LAST_POSITION)) {
                double distance = position.subtract(player.getData(ReliquifiedGoety.BOOTS_LAST_POSITION))
                        .horizontalDistance();
                if (player.onGround() && !player.isPassenger() && distance >= 2 && distance <= 16) {
                    ResearchRelicItem.awardExperience(ability, 1);
                }
            }
            player.setData(ReliquifiedGoety.BOOTS_LAST_POSITION, position);
        }
    }

}
