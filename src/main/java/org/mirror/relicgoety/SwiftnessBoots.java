package org.mirror.relicgoety;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SwiftnessBoots {
    private static final String FEET = "feet";
    private static final ResourceLocation SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "boots_of_swiftness");

    private SwiftnessBoots() {}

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
