package com.devcraft.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientBsodHandler {
    public static void openBsod(int durationTicks) {
        Minecraft.getInstance().setScreen(new BsodScreen(durationTicks));
    }
}
