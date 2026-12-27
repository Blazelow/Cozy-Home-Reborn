package net.luckystudio.cozyhome.client;

import net.luckystudio.cozyhome.network.SkyTiltPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

public final class SkyTiltSender {
    private SkyTiltSender() {
    }

    public static void send() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.send(new ServerboundCustomPayloadPacket(new SkyTiltPayload(shaderSunTilt())));
    }

    public static float shaderSunTilt() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            if (!(boolean) api.getMethod("isShaderPackInUse").invoke(iris)) return 0.0F;
            return (float) api.getMethod("getSunPathRotation").invoke(iris);
        } catch (ReflectiveOperationException | LinkageError e) {
            return 0.0F;
        }
    }
}
