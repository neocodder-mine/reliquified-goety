package org.mirror.relicgoety;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

final class SwiftnessBootsRenderer implements ICurioRenderer {
    private static final RenderType LAYER = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(
            ReliquifiedGoety.MOD_ID, "textures/entity/boots_of_swiftness.png"));

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slot, PoseStack pose, RenderLayerParent<T, M> parent,
            MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
            float partialTick, float age, float headYaw, float headPitch) {
        if (!"feet".equals(slot.identifier()) || !(slot.entity() instanceof Player)
                || !(parent.getModel() instanceof HumanoidModel<?> humanoid)) {
            return;
        }
        var vertices = buffers.getBuffer(LAYER);
        renderBoot(humanoid.rightLeg, pose, vertices, light, false);
        renderBoot(humanoid.leftLeg, pose, vertices, light, true);
    }

    private static void renderBoot(ModelPart leg, PoseStack pose, VertexConsumer vertices, int light, boolean mirror) {
        if (!leg.visible) {
            return;
        }
        pose.pushPose();
        leg.translateAndRotate(pose);
        SwiftnessBootsModel.render(pose, vertices, light, mirror);
        pose.popPose();
    }
}
