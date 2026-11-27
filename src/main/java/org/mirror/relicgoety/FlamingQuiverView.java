package org.mirror.relicgoety;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, value = Dist.CLIENT)
final class FlamingQuiverView {
    @SubscribeEvent
    static void showLowCharge(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.isPaused() || !player.isAlive() || player.isSpectator() || player.tickCount % 4 != 0) {
            return;
        }

        var ability = ReliquifiedGoety.FLAMING_QUIVER.get().equippedAbility(player, "back").orElse(null);
        if (ability == null) {
            return;
        }
        var stack = ability.getAbilitiesData().getRelicData().getStack();
        var charge = stack.getOrDefault(ReliquifiedGoety.QUIVER_CHARGE.get(), FlamingQuiver.ChargeState.EMPTY);
        long remaining = FlamingQuiver.shotsPerCharge(ability) - charge.shotsUsed();
        if (remaining < 1 || remaining > 5 || player.level().getGameTime() < charge.readyAt()) {
            return;
        }

        Vec3 ember;
        if (minecraft.options.getCameraType().isFirstPerson()) {
            var forward = player.getLookAngle();
            var right = Vec3.directionFromRotation(0, player.getYRot() + 90);
            ember = player.getEyePosition().add(forward.scale(0.75)).add(right.scale(0.24)).add(0, -0.28, 0);
        } else {
            var body = Vec3.directionFromRotation(0, player.yBodyRot);
            ember = player.position().subtract(body.scale(0.28)).add(0, player.getBbHeight() * 0.68, 0);
        }

        var random = player.getRandom();
        player.level().addParticle(ParticleTypes.FLAME,
                ember.x + (random.nextDouble() - 0.5) * 0.14, ember.y,
                ember.z + (random.nextDouble() - 0.5) * 0.14, 0, 0.015, 0);
    }
}
