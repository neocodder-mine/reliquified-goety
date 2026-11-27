package org.mirror.relicgoety.mixin.client;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeState.class)
public interface RenderTypeStateAccess {
    @Accessor("textureState")
    RenderStateShard.EmptyTextureStateShard relicgoety$textureState();
}
