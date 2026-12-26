package org.mirror.relicgoety;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, value = Dist.CLIENT)
public final class ScalkMaskView {
    private static int echoRange;
    private static LocalPlayer lastPlayer;
    private static boolean held;

    private ScalkMaskView() {}

    public static boolean outlined(Entity entity) {
        return echoRange > 0 && lastPlayer != null && entity.level() == lastPlayer.level()
                && entity instanceof LivingEntity living && living.distanceToSqr(lastPlayer) <= echoRange * echoRange
                && ResearchRelicItem.hostileTo(lastPlayer, living);
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        echoRange = 0;
        if (player != lastPlayer) {
            lastPlayer = player;
            held = false;
        }
        if (player == null) {
            return;
        }
        boolean charging = minecraft.screen == null && !minecraft.isPaused() && player.isAlive()
                && !player.isSpectator() && minecraft.options.keyShift.isDown() && minecraft.options.keyUse.isDown();
        var ability = charging ? ReliquifiedGoety.SCALK_MASK.get().equippedAbility(player, "head").orElse(null) : null;
        boolean active = ability != null;
        var cast = player.getExistingDataOrNull(ReliquifiedGoety.SCALK_MASK_CAST);
        if (active && cast != null && !cast.released() && cast.durationTicks() > 0
                && player.level().getGameTime() < cast.startedAt() + cast.durationTicks()
                && ability.getRankModifierData(ScalkMaskItem.ECHOLOCATION).isEnabled()) {
            echoRange = Math.clamp(Math.round(ResearchRelicItem.statValue(ability, ScalkMaskItem.RANGE)), 8, 15);
        }
        if (active != held || active && player.tickCount % 10 == 0) {
            PacketDistributor.sendToServer(new ScalkMaskInput(active));
            held = active;
        }
    }

    @SubscribeEvent
    static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (event.isUseItem() && player != null && minecraft.screen == null && minecraft.options.keyShift.isDown()
                && ReliquifiedGoety.SCALK_MASK.get().equippedAbility(player, "head").isPresent()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
