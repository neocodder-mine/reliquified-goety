package org.mirror.relicgoety;

import com.Polarice3.Goety.client.render.GulfTentacleRenderer;
import it.hurts.sskirillss.relics.client.style.base.RelicStyle;
import it.hurts.sskirillss.relics.init.RelicsRelicStyles;
import java.io.IOException;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    static void registerRelicStyles(FMLCommonSetupEvent event) {
        // Relics builds its style cache during client setup.
        for (var entry : ReliquifiedGoety.ITEMS.getEntries()) {
            if (entry.get() instanceof ResearchRelicItem relic) {
                RelicsRelicStyles.register(relic, () -> new RelicStyle() {
                    @Override
                    public ResourceLocation getTooltipFrameTexture(LivingEntity entity, ItemStack stack) {
                        return null;
                    }
                });
            }
        }
    }

    @SubscribeEvent
    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ReliquifiedGoety.THROWN_SEEDS.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ReliquifiedGoety.WATER_WHIP.get(), GulfTentacleRenderer::new);
    }

    @SubscribeEvent
    static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ReliquifiedGoety.RESONANCE_MARK.get(), ResonanceMarkParticle.Provider::new);
    }

    @SubscribeEvent
    static void registerShaders(RegisterShadersEvent event) throws IOException {
        GhostRenderBuffers.registerShader(event);
    }

    @SubscribeEvent
    static void registerModels(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) ScalkMaskModel::reload);
    }

    @SubscribeEvent
    static void registerCurios(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CuriosRendererRegistry.register(ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get(), SwiftnessBootsRenderer::new);
            CuriosRendererRegistry.register(ReliquifiedGoety.SCALK_MASK.get(), ScalkMaskRenderer::new);
        });
    }
}
