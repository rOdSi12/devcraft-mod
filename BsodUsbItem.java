package com.devcraft.mod.item;

import com.devcraft.mod.network.ModMessages;
import com.devcraft.mod.network.S2CBsodPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BsodUsbItem extends Item {
    private static final int BSOD_DURATION_TICKS = 160; // 8 секунд

    public BsodUsbItem(Properties properties) {
        super(properties);
    }

    private void triggerBsod(ServerPlayer victim, Player attacker, ItemStack stack) {
        ModMessages.sendToPlayer(new S2CBsodPacket(BSOD_DURATION_TICKS), victim);
        victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8F, 0.5F);
        victim.displayClientMessage(
                Component.literal("FATAL ERROR: система перезагружается...").withStyle(ChatFormatting.BLUE),
                true);

        if (!attacker.getAbilities().instabuild) {
            stack.shrink(1);
        }
        attacker.getCooldowns().addCooldown(this, 60);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide && target instanceof ServerPlayer victim) {
            triggerBsod(victim, player, stack);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && target instanceof ServerPlayer victim
                && attacker instanceof Player player) {
            triggerBsod(victim, player, stack);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player.isShiftKeyDown() && player instanceof ServerPlayer sp) {
            triggerBsod(sp, sp, stack);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Удар/ПКМ по другу: Синий экран на 8 сек (Shift+ПКМ — тест)")
                .withStyle(ChatFormatting.BLUE));
    }
}
