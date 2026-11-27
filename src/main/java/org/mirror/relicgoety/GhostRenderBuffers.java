package org.mirror.relicgoety;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import java.io.IOException;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import org.mirror.relicgoety.mixin.client.RenderTextureAccess;
import org.mirror.relicgoety.mixin.client.RenderTypeAccess;
import org.mirror.relicgoety.mixin.client.RenderTypeStateAccess;

public final class GhostRenderBuffers {
    private static final Set<RenderType> GLINT = Set.of(RenderType.armorEntityGlint(),
            RenderType.glint(), RenderType.glintTranslucent(), RenderType.entityGlint(), RenderType.entityGlintDirect());
    private static final VertexConsumer DISCARD = VertexMultiConsumer.create(new VertexConsumer[0]);

    private static ShaderInstance ghostSkinShader;
    private static final BiFunction<ResourceLocation, Boolean, RenderType> GHOST_SKIN = Util.memoize(
            (texture, outline) -> RenderType.create("relicgoety_ghost_skin", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 1536, true, true, RenderType.CompositeState.builder()
                            .setShaderState(new RenderStateShard.ShaderStateShard(() -> ghostSkinShader))
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                            .setCullState(RenderStateShard.NO_CULL)
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .createCompositeState(outline)));

    private GhostRenderBuffers() {}

    static void registerShader(RegisterShadersEvent event) throws IOException {
        var id = ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "ghost_skin");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.NEW_ENTITY),
                shader -> ghostSkinShader = shader);
    }

    public static MultiBufferSource forPlayer(Player player, MultiBufferSource buffers) {
        if (!GhostForm.active(player)) {
            return buffers;
        }
        var skin = player instanceof AbstractClientPlayer client ? client.getSkin().texture() : null;
        return type -> {
            // Glint vertices have no alpha channel and would remain opaque.
            if (GLINT.contains(type)) {
                return DISCARD;
            }
            if (type.format() != DefaultVertexFormat.NEW_ENTITY || type.mode() != VertexFormat.Mode.QUADS
                    || !(type instanceof RenderTypeAccess composite)) {
                return buffers.getBuffer(type);
            }
            var state = (RenderTypeStateAccess) (Object) composite.relicgoety$state();
            if (!(state.relicgoety$textureState() instanceof RenderTextureAccess textureState)) {
                return buffers.getBuffer(type);
            }
            var texture = textureState.relicgoety$texture().orElse(null);
            if (texture == null) {
                return buffers.getBuffer(type);
            }
            boolean outline = type.outline().isPresent();
            var translucent = texture.equals(skin) && ghostSkinShader != null
                    ? GHOST_SKIN.apply(texture, outline) : RenderType.entityTranslucent(texture, outline);
            return new VertexConsumerWrapper(buffers.getBuffer(translucent)) {
                @Override
                public VertexConsumer setColor(int red, int green, int blue, int alpha) {
                    return super.setColor(red, green, blue, (alpha + 1) / 2);
                }
            };
        };
    }
}
