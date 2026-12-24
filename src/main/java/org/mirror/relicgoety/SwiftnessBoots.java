package org.mirror.relicgoety;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public final class SwiftnessBoots {
    private static final String FEET = "feet";
    private static final java.util.UUID SPEED_ID = java.util.UUID.nameUUIDFromBytes(
            "relicgoety:boots_of_swiftness".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private SwiftnessBoots() {}

    static void onPlayerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        var boots = ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get();
        var ability = boots.equippedAbility(player, FEET).orElse(null);
        var applied = speed.getModifier(SPEED_ID);
        if (ability == null) {
            if (applied != null) {
                speed.removeModifier(SPEED_ID);
            }
            if (ReliquifiedGoety.BOOTS_LAST_POSITION.has(player)) {
                ReliquifiedGoety.BOOTS_LAST_POSITION.remove(player);
            }
            return;
        }
        double bonus = Math.round(ResearchRelicItem.statValue(ability, BootsOfSwiftnessItem.SPEED)) / 100.0;
        if (applied == null || applied.getAmount() != bonus) {
            if (applied != null) speed.removeModifier(SPEED_ID);
            speed.addTransientModifier(new AttributeModifier(SPEED_ID, "relicgoety:boots_of_swiftness", bonus,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if ((player.tickCount + player.getId()) % 20 == 0) {
            var position = player.position();
            if (ReliquifiedGoety.BOOTS_LAST_POSITION.has(player)) {
                double distance = position.subtract(ReliquifiedGoety.BOOTS_LAST_POSITION.get(player))
                        .horizontalDistance();
                if (player.onGround() && !player.isPassenger() && distance >= 2 && distance <= 16) {
                    ResearchRelicItem.awardExperience(ability, 1);
                }
            }
            ReliquifiedGoety.BOOTS_LAST_POSITION.set(player, position);
        }
    }

}
