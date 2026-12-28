package com.facetime.network.packets;

import com.facetime.client.VideoRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class VideoFramePacket {
    private final byte[] frameData;
    private final boolean isFromApp;

    public VideoFramePacket(byte[] frameData, boolean isFromApp) {
        this.frameData = frameData;
        this.isFromApp = isFromApp;
    }

    public static void encode(VideoFramePacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.frameData.length);
        buf.writeBytes(msg.frameData);
        buf.writeBoolean(msg.isFromApp);
    }

    public static VideoFramePacket decode(FriendlyByteBuf buf) {
        int length = buf.readInt();
        byte[] data = new byte[length];
        buf.readBytes(data);
        boolean isFromApp = buf.readBoolean();
        return new VideoFramePacket(data, isFromApp);
    }

    public static void handle(VideoFramePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getDirection().getReceptionSide().isClient()) {
                VideoRenderer.receiveFrame(msg.frameData, msg.isFromApp);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
