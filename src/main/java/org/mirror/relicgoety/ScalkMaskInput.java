package org.mirror.relicgoety;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

record ScalkMaskInput(boolean held) implements CustomPacketPayload {
    static final Type<ScalkMaskInput> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "scalk_mask_input"));
    static final StreamCodec<RegistryFriendlyByteBuf, ScalkMaskInput> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> buffer.writeBoolean(packet.held()),
            buffer -> new ScalkMaskInput(buffer.readBoolean()));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, ScalkMaskInput::handle);
    }

    private static void handle(ScalkMaskInput packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ScalkMask.setInput(player, packet.held());
            }
        });
    }

    @Override
    public Type<ScalkMaskInput> type() {
        return TYPE;
    }
}
