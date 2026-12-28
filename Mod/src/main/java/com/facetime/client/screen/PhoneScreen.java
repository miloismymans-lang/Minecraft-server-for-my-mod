package com.facetime.client.screen;

import com.facetime.client.CallManager;
import com.facetime.client.VideoRenderer;
import com.facetime.client.VirtualCamera;
import com.facetime.menu.PhoneMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PhoneScreen extends AbstractContainerScreen<PhoneMenu> {
    private EditBox phoneNumberField;
    private Button callButton;
    private Button hangupButton;
    private Button cameraToggleButton;

    public PhoneScreen(PhoneMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    protected void init() {
        super.init();
        
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // Phone number input field
        this.phoneNumberField = new EditBox(this.font, x + 20, y + 20, 120, 20, Component.literal("Phone Number"));
        this.phoneNumberField.setMaxLength(10);
        this.addWidget(this.phoneNumberField);

        // Call button
        this.callButton = Button.builder(Component.literal("Call"), button -> {
            String number = phoneNumberField.getValue();
            if (!number.isEmpty()) {
                CallManager.makeCall(number);
            }
        }).bounds(x + 20, y + 50, 60, 20).build();
        this.addRenderableWidget(this.callButton);

        // Hangup button
        this.hangupButton = Button.builder(Component.literal("Hang Up"), button -> {
            CallManager.endCall();
            VirtualCamera.stopStreaming();
        }).bounds(x + 90, y + 50, 60, 20).build();
        this.addRenderableWidget(this.hangupButton);

        // Camera toggle button
        this.cameraToggleButton = Button.builder(Component.literal("Camera: OFF"), button -> {
            if (VirtualCamera.isStreaming()) {
                VirtualCamera.stopStreaming();
                button.setMessage(Component.literal("Camera: OFF"));
            } else {
                VirtualCamera.startStreaming();
                button.setMessage(Component.literal("Camera: ON"));
            }
        }).bounds(x + 160, y + 50, 80, 20).build();
        this.addRenderableWidget(this.cameraToggleButton);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // Background
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF2B2B2B);
        guiGraphics.fill(x + 5, y + 5, x + this.imageWidth - 5, y + this.imageHeight - 5, 0xFF1A1A1A);

        // Video feed area
        if (VideoRenderer.hasVideoFeed()) {
            ResourceLocation videoTexture = VideoRenderer.getVideoTexture();
            if (videoTexture != null) {
                RenderSystem.setShaderTexture(0, videoTexture);
                guiGraphics.blit(videoTexture, x + 20, y + 80, 0, 0, 216, 140, 216, 140);
            }
        } else {
            guiGraphics.fill(x + 20, y + 80, x + 236, y + 220, 0xFF000000);
            guiGraphics.drawCenteredString(this.font, "No Video Feed", x + 128, y + 145, 0xFFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.phoneNumberField.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        // Update camera button text
        if (VirtualCamera.isStreaming()) {
            this.cameraToggleButton.setMessage(Component.literal("Camera: ON"));
        } else {
            this.cameraToggleButton.setMessage(Component.literal("Camera: OFF"));
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, 8, 6, 0xFFFFFF, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        // Don't disconnect when closing screen, only stop camera if not in call
        if (!CallManager.isInCall()) {
            VirtualCamera.stopStreaming();
        }
    }
}
