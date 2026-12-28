package com.facetime.client;

import com.facetime.FacetimeMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public class VirtualCamera {
    private static boolean isStreaming = false;
    private static long lastFrameTime = 0;
    private static final long FRAME_INTERVAL = 33; // ~30 FPS

    public static void startStreaming() {
        isStreaming = true;
        FacetimeMod.LOGGER.info("Virtual camera streaming started");
    }

    public static void stopStreaming() {
        isStreaming = false;
        FacetimeMod.LOGGER.info("Virtual camera streaming stopped");
    }

    public static void tick() {
        if (!isStreaming || !CallManager.isInCall()) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFrameTime < FRAME_INTERVAL) {
            return;
        }
        lastFrameTime = currentTime;

        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getMainRenderTarget() != null) {
                captureAndSendFrame(mc);
            }
        } catch (Exception e) {
            FacetimeMod.LOGGER.error("Error capturing virtual camera frame", e);
        }
    }

    private static void captureAndSendFrame(Minecraft mc) {
        try {
            int width = mc.getMainRenderTarget().width;
            int height = mc.getMainRenderTarget().height;
            
            // Capture the framebuffer
            NativeImage screenshot = new NativeImage(width, height, false);
            mc.getMainRenderTarget().bindRead();
            screenshot.downloadTexture(0, false);
            screenshot.flipY();
            
            // Convert to BufferedImage
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            ByteBuffer buffer = screenshot.asByteBuffer();
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int i = (x + y * width) * 4;
                    int r = buffer.get(i) & 0xFF;
                    int g = buffer.get(i + 1) & 0xFF;
                    int b = buffer.get(i + 2) & 0xFF;
                    image.setRGB(x, y, (r << 16) | (g << 8) | b);
                }
            }
            
            screenshot.close();
            
            // Compress and send
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", baos);
            byte[] frameData = baos.toByteArray();
            
            CallManager.sendVideoFrame(frameData);
        } catch (Exception e) {
            FacetimeMod.LOGGER.error("Error processing frame", e);
        }
    }

    public static boolean isStreaming() {
        return isStreaming;
    }
}
