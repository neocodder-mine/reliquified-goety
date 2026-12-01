package org.mirror.relicgoety;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record ScalkMaskCast(long startedAt, int durationTicks, boolean released) {
    static final ScalkMaskCast EMPTY = new ScalkMaskCast(0, 0, false);
    static final int RELEASE_TICKS = 46;

    static final StreamCodec<RegistryFriendlyByteBuf, ScalkMaskCast> STREAM_CODEC = StreamCodec.of(
            (buffer, cast) -> {
                buffer.writeLong(cast.startedAt());
                buffer.writeVarInt(cast.durationTicks());
                buffer.writeBoolean(cast.released());
            },
            buffer -> new ScalkMaskCast(buffer.readLong(), buffer.readVarInt(), buffer.readBoolean()));
}
