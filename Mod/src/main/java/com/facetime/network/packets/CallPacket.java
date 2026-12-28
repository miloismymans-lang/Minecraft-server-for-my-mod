package com.facetime.network.packets;

import com.facetime.client.CallManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CallPacket {
    private final String phoneNumber;
    private final boolean isIncoming;
    private final boolean isHangup;

    public CallPacket(String phoneNumber, boolean isIncoming, boolean isHangup) {
        this.phoneNumber = phoneNumber;
        this.isIncoming = isIncoming;
        this.isHangup = isHangup;
    }

    public static void encode(CallPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.phoneNumber);
        buf.writeBoolean(msg.isIncoming);
        buf.writeBoolean(msg.isHangup);
    }

    public static CallPacket decode(FriendlyByteBuf buf) {
        return new CallPacket(buf.readUtf(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(CallPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getDirection().getReceptionSide().isClient()) {
                CallManager.handleCall(msg.phoneNumber, msg.isIncoming, msg.isHangup);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
