package com.facetime.network;

import com.facetime.FacetimeMod;
import com.facetime.network.packets.CallPacket;
import com.facetime.network.packets.VideoFramePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath(FacetimeMod.MODID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    
    private static int id() {
        return packetId++;
    }

    public static void register() {
        INSTANCE.messageBuilder(CallPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
            .decoder(CallPacket::decode)
            .encoder(CallPacket::encode)
            .consumerMainThread(CallPacket::handle)
            .add();

        INSTANCE.messageBuilder(VideoFramePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
            .decoder(VideoFramePacket::decode)
            .encoder(VideoFramePacket::encode)
            .consumerMainThread(VideoFramePacket::handle)
            .add();
            
        FacetimeMod.LOGGER.info("Network handler registered");
    }
}
