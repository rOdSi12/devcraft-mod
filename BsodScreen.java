package com.devcraft.mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BsodScreen extends Screen {
    private final int totalTicks;
    private int ticksLeft;

    public BsodScreen(int durationTicks) {
        super(Component.literal("BSOD"));
        this.totalTicks = Math.max(durationTicks, 20);
        this.ticksLeft = this.totalTicks;
    }

    @Override
    public void tick() {
        super.tick();
        this.ticksLeft--;
        if (this.ticksLeft <= 0) {
            this.onClose();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0xFF0078D7);

        int marginX = Math.max(24, this.width / 8);
        int startY = Math.max(24, this.height / 6);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(4.0F, 4.0F, 1.0F);
        guiGraphics.drawString(this.font, ":(", (int) (marginX / 4.0F), (int) (startY / 4.0F), 0xFFFFFFFF, false);
        guiGraphics.pose().popPose();

        int y = startY + 54;
        guiGraphics.drawString(this.font,
                "На вашем ПК возникла проблема, и его необходимо перезагрузить.",
                marginX, y, 0xFFFFFFFF, false);
        y += 14;
        guiGraphics.drawString(this.font,
                "Выполняется обновление Windows. Не выключайте компьютер.",
                marginX, y, 0xFFFFFFFF, false);

        int progress = (int) (((float) (this.totalTicks - this.ticksLeft) / this.totalTicks) * 99.0F);
        y += 26;
        guiGraphics.drawString(this.font, progress + "% завершено", marginX, y, 0xFFFFFFFF, false);

        y += 28;
        guiGraphics.drawString(this.font,
                "Код остановки: OKHOTA_BROKE_PROD_EXCEPTION",
                marginX, y, 0xFFE0E0E0, false);
        y += 13;
        guiGraphics.drawString(this.font,
                "Если ошибка повторится, позовите Охоту (он скажет: «попробуй перезагрузить»).",
                marginX, y, 0xFFE0E0E0, false);
        y += 13;
        guiGraphics.drawString(this.font,
                "Перезагрузка через " + ((this.ticksLeft + 19) / 20) + " сек...",
                marginX, y, 0xFFE0E0E0, false);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
