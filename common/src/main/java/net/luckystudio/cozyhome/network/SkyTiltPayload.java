package net.luckystudio.cozyhome.network;

import io.netty.buffer.ByteBuf;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record SkyTiltPayload(float degrees) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SkyTiltPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CozyHome.MOD_ID, "sky_tilt"));
    public static final StreamCodec<ByteBuf, SkyTiltPayload> CODEC =
            ByteBufCodecs.FLOAT.map(SkyTiltPayload::new, SkyTiltPayload::degrees);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void apply(Player player) {
        if (player.getVehicle() instanceof SeatEntity seat) seat.setSkyTilt(this.degrees);
    }
}
