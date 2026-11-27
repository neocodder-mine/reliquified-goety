package org.mirror.relicgoety.mixin.client;

import java.util.Optional;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderStateShard.TextureStateShard.class)
public interface RenderTextureAccess {
    @Accessor("texture")
    Optional<ResourceLocation> relicgoety$texture();
}
