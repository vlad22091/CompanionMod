package com.vlad22091.companionmod.client;

import com.vlad22091.companionmod.entity.CompanionType;
import com.vlad22091.companionmod.network.SelectCompanionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class CompanionSelectScreen extends Screen {

    private static final int BUTTON_WIDTH = 120;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 8;

    public CompanionSelectScreen() {
        super(Component.translatable("screen.companionmod.select.title"));
    }

    @Override
    protected void init() {
        CompanionType[] types = CompanionType.values();
        int totalWidth = types.length * BUTTON_WIDTH + (types.length - 1) * GAP;
        int startX = (this.width - totalWidth) / 2;
        int y = this.height / 2 - BUTTON_HEIGHT / 2;

        for (int i = 0; i < types.length; i++) {
            CompanionType type = types[i];
            Component label = Component.translatable(
                    "companionmod.type." + type.name().toLowerCase() + ".name");

            this.addRenderableWidget(Button.builder(label, button -> {
                PacketDistributor.sendToServer(new SelectCompanionPayload(type));
                this.onClose();
            }).bounds(startX + i * (BUTTON_WIDTH + GAP), y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 40, 0xFFFFFF);
    }
}