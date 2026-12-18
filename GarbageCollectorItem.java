package com.devcraft.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GarbageCollectorItem extends Item {
    public GarbageCollectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            int removedCount = 0;
            for (int i = 0; i < player.getInventory().items.size(); i++) {
                ItemStack slotStack = player.getInventory().items.get(i);
                if (slotStack.is(ModItems.GARBAGE_OBJECT.get()) || slotStack.is(ModItems.MEMORY_LEAK.get())) {
                    removedCount += slotStack.getCount();
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
            }

            if (removedCount > 0) {
                player.inventoryMenu.broadcastChanges();
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.2F);
                player.displayClientMessage(
                        Component.literal("GC очистил " + (removedCount * 512) + " MB памяти!")
                                .withStyle(ChatFormatting.GREEN),
                        true);

                if (!player.getAbilities().instabuild) {
                    heldStack.shrink(1);
                }
            } else {
                player.displayClientMessage(
                        Component.literal("Утечек памяти не найдено.").withStyle(ChatFormatting.GRAY),
                        true);
            }
        }

        return InteractionResultHolder.sidedSuccess(heldStack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("ПКМ: удалить все утечки и мусор из инвентаря")
                .withStyle(ChatFormatting.GREEN));
    }
}
