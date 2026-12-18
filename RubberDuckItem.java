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

public class RubberDuckItem extends Item {
    private static final String[] QUOTES = {
            "Уточка: А ты точно сохранил файл?",
            "Уточка: Проверь точку с запятой на 42-й строке.",
            "Уточка: На моем компьютере всё работает!",
            "Уточка: Попробуй перезагрузить сервер.",
            "Уточка: Кря. Это не баг, это фича.",
            "Уточка: Охота бы уже давно всё починил (или уронил прод).",
            "Уточка: Не переживай, у Охоты это тоже компилировалось с 17-го раза."
    };

    public RubberDuckItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CHICKEN_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.8F);

            String quote = QUOTES[level.random.nextInt(QUOTES.length)];
            player.displayClientMessage(Component.literal(quote).withStyle(ChatFormatting.YELLOW), true);
            player.getCooldowns().addCooldown(this, 40);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Лучший друг программиста. Держи в левой руке при компиляции.")
                .withStyle(ChatFormatting.YELLOW));
    }
}
