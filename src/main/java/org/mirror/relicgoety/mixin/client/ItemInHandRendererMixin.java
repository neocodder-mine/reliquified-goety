package org.mirror.relicgoety.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.mirror.relicgoety.GhostRenderBuffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
    @ModifyArg(method = "renderHandsWithItems",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"),
            index = 8, require = 2)
    private MultiBufferSource relicgoety$renderGhostHand(AbstractClientPlayer player, float partialTick, float pitch,
                                                        InteractionHand hand, float swing, ItemStack item, float equipped,
                                                        PoseStack pose, MultiBufferSource buffers, int light) {
        return GhostRenderBuffers.forPlayer(player, buffers);
    }

    @ModifyArg(method = "renderHandsWithItems",
            at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraftforge/client/ForgeHooksClient;renderSpecificFirstPersonHand(Lnet/minecraft/world/InteractionHand;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IFFFFLnet/minecraft/world/item/ItemStack;)Z"),
            index = 2)
    private MultiBufferSource relicgoety$renderCustomGhostHand(MultiBufferSource buffers) {
        var player = Minecraft.getInstance().player;
        return player == null ? buffers : GhostRenderBuffers.forPlayer(player, buffers);
    }
}
