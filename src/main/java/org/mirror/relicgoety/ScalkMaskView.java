package org.mirror.relicgoety;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.network.PacketDistributor;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, value = Dist.CLIENT)
final class ScalkMaskView {
    private static LocalPlayer lastPlayer;
    private static boolean held;

    private ScalkMaskView() {}

    static void animate(ScalkMaskInput.Animation animation) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var entity = level.getEntity(animation.playerId());
        if (entity == null) return;
        if (animation.cast().equals(ScalkMaskCast.EMPTY)) {
            ReliquifiedGoety.SCALK_MASK_CAST.remove(entity);
        } else {
            ReliquifiedGoety.SCALK_MASK_CAST.set(entity, animation.cast());
        }
    }

    private static boolean canCharge(LocalPlayer player) {
        var item = player.getMainHandItem().getItem();
        if (item instanceof CompulsionPearlItem || item instanceof ResonanceBeadsItem
                || item instanceof GhosteCloackItem || item instanceof AbsorptionRingItem) return false;
        return ReliquifiedGoety.SCALK_MASK.get().equippedAbility(player, "head").isPresent();
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != lastPlayer) {
            lastPlayer = player;
            held = false;
        }
        if (player == null) {
            return;
        }
        boolean active = minecraft.screen == null && !minecraft.isPaused() && player.isAlive()
                && !player.isSpectator() && minecraft.options.keyShift.isDown() && minecraft.options.keyUse.isDown()
                && canCharge(player);
        if (active != held || active && player.tickCount % 10 == 0) {
            ScalkMaskInput.CHANNEL.sendToServer(new ScalkMaskInput(active));
            held = active;
        }
    }

    @SubscribeEvent
    static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (event.isUseItem() && player != null && minecraft.screen == null && minecraft.options.keyShift.isDown()
                && canCharge(player)) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
