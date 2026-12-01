package org.mirror.relicgoety;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

final class ScalkMaskRenderer implements ICurioRenderer {
    private static final RenderType BASE = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(
            ReliquifiedGoety.MOD_ID, "textures/entity/scalk_mask_base.png"));
    private static final RenderType MEMBRANES = RenderType.entityTranslucentCull(ResourceLocation.fromNamespaceAndPath(
            ReliquifiedGoety.MOD_ID, "textures/entity/scalk_mask_membranes.png"));

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slot, PoseStack pose, RenderLayerParent<T, M> parent,
            MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
            float partialTick, float age, float headYaw, float headPitch) {
        var model = ScalkMaskModel.instance;
        if (model == null || !"head".equals(slot.identifier()) || !(slot.entity() instanceof Player player)
                || !(parent.getModel() instanceof HumanoidModel<?> humanoid) || !humanoid.head.visible) {
            return;
        }

        model.setupAnim(player, limbSwing, limbSwingAmount, player.tickCount + partialTick, headYaw, headPitch);
        pose.pushPose();
        humanoid.head.translateAndRotate(pose);
        CustomHeadLayer.translateToHead(pose, false);
        var itemModel = Minecraft.getInstance().getItemRenderer().getModel(stack, player.level(), player, 0);
        itemModel.getTransforms().getTransform(ItemDisplayContext.HEAD).apply(false, pose);
        // Item models are centered at Y=8; the animated model is centered at Y=6.5.
        pose.translate(0, -1.5F / 16F, 0);
        model.renderLayer(pose, buffers.getBuffer(BASE), light, 0);
        model.renderLayer(pose, buffers.getBuffer(MEMBRANES), light, 1);
        pose.popPose();
    }
}
