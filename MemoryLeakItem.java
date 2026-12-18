package com.devcraft.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MemoryLeakItem extends Item {
    public MemoryLeakItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide) return;
        if (!(entity instanceof Player player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        if (level.getGameTime() % 300 == 0) {
            List<Integer> emptySlots = new ArrayList<>();
            for (int i = 0; i < player.getInventory().items.size(); i++) {
                if (player.getInventory().items.get(i).isEmpty()) {
                    emptySlots.add(i);
                }
            }

            if (!emptySlots.isEmpty()) {
                int randomSlot = emptySlots.get(level.random.nextInt(emptySlots.size()));
                player.getInventory().setItem(randomSlot, new ItemStack(ModItems.GARBAGE_OBJECT.get()));
                player.inventoryMenu.broadcastChanges();

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8F, 0.6F);
                player.displayClientMessage(
                        Component.literal("[WARN] OutOfMemoryError: +512 MB мусора").withStyle(ChatFormatting.RED),
                        true);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Подкинь другу. Забивает инвентарь каждые 15 сек.")
                .withStyle(ChatFormatting.DARK_RED));
    }
}
