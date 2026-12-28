package com.facetime.client;

import com.facetime.FacetimeMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.concurrent.ConcurrentLinkedQueue;

public class VideoRenderer {
    private static DynamicTexture videoTexture;
    private static ResourceLocation videoTextureLocation;
    private static final ConcurrentLinkedQueue<byte[]> frameQueue = new ConcurrentLinkedQueue<>();
    private static BufferedImage currentFrame;

    public static void initialize() {
        videoTextureLocation = ResourceLocation.fromNamespaceAndPath(FacetimeMod.MODID, "video_feed");
    }

    public static void receiveFrame(byte[] frameData, boolean isFromApp) {
        frameQueue.offer(frameData);
    }

    public static void updateFrame() {
        byte[] frameData = frameQueue.poll();
        if (frameData != null) {
            try {
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(frameData));
                if (image != null) {
                    currentFrame = image;
                    
                    if (videoTexture == null || videoTexture.getPixels() == null) {
                        videoTexture = new DynamicTexture(image);
                        Minecraft.getInstance().getTextureManager().register(videoTextureLocation, videoTexture);
                    } else {
                        videoTexture.setPixels(image);
                        videoTexture.upload();
                    }
                }
            } catch (Exception e) {
                FacetimeMod.LOGGER.error("Error processing video frame", e);
            }
        }
    }

    public static ResourceLocation getVideoTexture() {
        return videoTextureLocation;
    }

    public static boolean hasVideoFeed() {
        return currentFrame != null;
    }

    public static void clearVideoFeed() {
        currentFrame = null;
        frameQueue.clear();
    }
}
