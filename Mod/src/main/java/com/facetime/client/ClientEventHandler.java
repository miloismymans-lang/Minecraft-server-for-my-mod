package com.facetime.client;

import com.facetime.FacetimeMod;
import com.facetime.client.screen.PhoneScreen;
import com.facetime.init.ModMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = FacetimeMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEventHandler {
    
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.PHONE_MENU.get(), PhoneScreen::new);
            VideoRenderer.initialize();
            FacetimeMod.LOGGER.info("Client setup complete - screens registered");
        });
    }
}

@Mod.EventBusSubscriber(modid = FacetimeMod.MODID, value = Dist.CLIENT)
class ClientForgeEventHandler {
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            VirtualCamera.tick();
            VideoRenderer.updateFrame();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        CallManager.connectToServer();
    }

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CallManager.disconnect();
        VirtualCamera.stopStreaming();
    }
}
