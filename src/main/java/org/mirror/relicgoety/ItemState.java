package org.mirror.relicgoety;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

record ItemState<T>(String key, Codec<T> codec, T empty) {
    T get(ItemStack stack) {
        var tag = stack.getTagElement(ReliquifiedGoety.MOD_ID);
        if (tag == null || !tag.contains(key)) return empty;
        return codec.parse(NbtOps.INSTANCE, tag.get(key)).result().orElse(empty);
    }

    void set(ItemStack stack, T state) {
        var tag = codec.encodeStart(NbtOps.INSTANCE, state).getOrThrow(false, message -> {});
        stack.getOrCreateTagElement(ReliquifiedGoety.MOD_ID).put(key, tag);
    }
}
