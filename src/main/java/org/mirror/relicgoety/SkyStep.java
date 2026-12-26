package org.mirror.relicgoety;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

enum SkyStep implements CustomPacketPayload {
    INSTANCE;

    private static final Type<SkyStep> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "sky_step"));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, StreamCodec.unit(INSTANCE),
                (packet, context) -> context.enqueueWork(() -> SkyWalking.requestJump(context.player())));
    }

    @Override
    public Type<SkyStep> type() {
        return TYPE;
    }
}
