package com.devcraft.mod.network;

import com.devcraft.mod.client.ClientBsodHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CBsodPacket {
    private final int durationTicks;

    public S2CBsodPacket(int durationTicks) {
        this.durationTicks = durationTicks;
    }

    public S2CBsodPacket(FriendlyByteBuf buf) {
        this.durationTicks = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(this.durationTicks);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientBsodHandler.openBsod(this.durationTicks));
        context.setPacketHandled(true);
    }
}
