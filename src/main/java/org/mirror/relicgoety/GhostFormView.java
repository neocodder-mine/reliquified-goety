package org.mirror.relicgoety;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, value = Dist.CLIENT)
final class GhostFormView {
    @SubscribeEvent
    static void hideWorldInsideBlocks(RenderGuiEvent.Pre event) {
        var player = Minecraft.getInstance().player;
        if (player == null || !GhostForm.active(player)) {
            return;
        }
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var pos = BlockPos.containing(camera);
        var state = player.level().getBlockState(pos);
        if (state.getCollisionShape(player.level(), pos).toAabbs().stream()
                .anyMatch(box -> box.move(pos).contains(camera))) {
            var graphics = event.getGuiGraphics();
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0xFF120D20);
        }
    }
}
