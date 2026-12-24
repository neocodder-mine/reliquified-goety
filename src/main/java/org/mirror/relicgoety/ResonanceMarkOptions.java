package org.mirror.relicgoety;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

record ResonanceMarkOptions(int entityId) implements ParticleOptions {
    static final Codec<ResonanceMarkOptions> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(Codec.INT.fieldOf("entity_id").forGetter(ResonanceMarkOptions::entityId))
                    .apply(instance, ResonanceMarkOptions::new));
    static final Deserializer<ResonanceMarkOptions> DESERIALIZER = new Deserializer<>() {
        @Override
        public ResonanceMarkOptions fromCommand(ParticleType<ResonanceMarkOptions> type,
                com.mojang.brigadier.StringReader reader) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            return new ResonanceMarkOptions(reader.readInt());
        }

        @Override
        public ResonanceMarkOptions fromNetwork(ParticleType<ResonanceMarkOptions> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new ResonanceMarkOptions(buffer.readVarInt());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
    }

    @Override
    public String writeToString() {
        return "relicgoety:resonance_mark " + entityId;
    }

    @Override
    public ParticleType<ResonanceMarkOptions> getType() {
        return ReliquifiedGoety.RESONANCE_MARK.get();
    }
}
