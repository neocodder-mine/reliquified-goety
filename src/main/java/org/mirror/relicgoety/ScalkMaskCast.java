package org.mirror.relicgoety;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record ScalkMaskCast(Set<Integer> targets) {
    static final ScalkMaskCast EMPTY = new ScalkMaskCast(Set.of());

    static final StreamCodec<RegistryFriendlyByteBuf, ScalkMaskCast> STREAM_CODEC = StreamCodec.of(
            (buffer, cast) -> buffer.writeCollection(cast.targets(), (buf, id) -> buf.writeVarInt(id)),
            buffer -> new ScalkMaskCast(buffer.readCollection(HashSet::new, buf -> buf.readVarInt())));
}
