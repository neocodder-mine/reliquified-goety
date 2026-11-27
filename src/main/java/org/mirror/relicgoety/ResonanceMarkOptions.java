package org.mirror.relicgoety;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record ResonanceMarkOptions(int entityId) implements ParticleOptions {
    static final MapCodec<ResonanceMarkOptions> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(Codec.INT.fieldOf("entity_id").forGetter(ResonanceMarkOptions::entityId))
                    .apply(instance, ResonanceMarkOptions::new));
    static final StreamCodec<RegistryFriendlyByteBuf, ResonanceMarkOptions> STREAM_CODEC = StreamCodec.of(
            (buffer, options) -> buffer.writeVarInt(options.entityId()),
            buffer -> new ResonanceMarkOptions(buffer.readVarInt()));

    @Override
    public ParticleType<ResonanceMarkOptions> getType() {
        return ReliquifiedGoety.RESONANCE_MARK.get();
    }
}
