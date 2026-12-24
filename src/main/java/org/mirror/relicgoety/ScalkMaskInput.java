package org.mirror.relicgoety;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

record ScalkMaskInput(boolean held) {
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ReliquifiedGoety.MOD_ID, "mask"), () -> "1", "1"::equals, "1"::equals);

    static void register() {
        CHANNEL.messageBuilder(ScalkMaskInput.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((packet, buffer) -> buffer.writeBoolean(packet.held()))
                .decoder(buffer -> new ScalkMaskInput(buffer.readBoolean()))
                .consumerMainThread((packet, context) -> {
                    var player = context.get().getSender();
                    if (player != null) ScalkMask.setInput(player, packet.held());
                }).add();
        CHANNEL.messageBuilder(Animation.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buffer) -> {
                    buffer.writeVarInt(packet.playerId());
                    buffer.writeLong(packet.cast().startedAt());
                    buffer.writeVarInt(packet.cast().durationTicks());
                    buffer.writeBoolean(packet.cast().released());
                })
                .decoder(buffer -> new Animation(buffer.readVarInt(),
                        new ScalkMaskCast(buffer.readLong(), buffer.readVarInt(), buffer.readBoolean())))
                .consumerMainThread((packet, context) -> ScalkMaskView.animate(packet)).add();
    }

    record Animation(int playerId, ScalkMaskCast cast) {}

    static void sync(ServerPlayer player, ScalkMaskCast cast) {
        if (cast == ScalkMaskCast.EMPTY) ReliquifiedGoety.SCALK_MASK_CAST.remove(player);
        else ReliquifiedGoety.SCALK_MASK_CAST.set(player, cast);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Animation(player.getId(), cast));
    }
}
