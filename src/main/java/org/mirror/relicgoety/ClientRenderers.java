package org.mirror.relicgoety;

import com.Polarice3.Goety.client.render.GulfTentacleRenderer;
import java.io.IOException;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@EventBusSubscriber(modid = ReliquifiedGoety.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class ClientRenderers {
    private ClientRenderers() {}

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
        event.registerReloadListener((ResourceManagerReloadListener) AbilityCards::reload);
    }

    @SubscribeEvent
    static void registerCurios(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            var flawless = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "flawless");
            for (var entry : ReliquifiedGoety.ITEMS.getEntries()) {
                if (entry.get() instanceof ResearchRelicItem relic) {
                    net.minecraft.client.renderer.item.ItemProperties.register(relic, flawless,
                            (stack, level, player, seed) -> relic.isFlawless(stack) ? 1 : 0);
                }
            }
            CuriosRendererRegistry.register(ReliquifiedGoety.BOOTS_OF_SWIFTNESS.get(), SwiftnessBootsRenderer::new);
            CuriosRendererRegistry.register(ReliquifiedGoety.SCALK_MASK.get(), ScalkMaskRenderer::new);
        });
    }
}
