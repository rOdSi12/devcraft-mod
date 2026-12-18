package com.devcraft.mod.block.entity;

import com.devcraft.mod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LaptopBlockEntity extends BlockEntity {
    public static final int MAX_PROGRESS = 200; // 10 секунд

    private boolean isCompiling = false;
    private int progress = 0;
    private boolean hasDuckBonus = false;

    public LaptopBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAPTOP_BE.get(), pos, state);
    }

    public boolean isCompiling() {
        return this.isCompiling;
    }

    public int getProgressPercent() {
        return Math.min(100, (int) ((this.progress / (float) MAX_PROGRESS) * 100.0F));
    }

    public void startCompiling(boolean withDuckBonus) {
        this.isCompiling = true;
        this.progress = 0;
        this.hasDuckBonus = withDuckBonus;
        setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LaptopBlockEntity be) {
        if (level.isClientSide || !be.isCompiling) return;

        be.progress++;

        if (be.progress % 20 == 0 && level instanceof ServerLevel serverLevel) {
            float pitch = 1.5F + level.random.nextFloat() * 0.5F;
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.4F, pitch);

            serverLevel.sendParticles(
                    be.progress > MAX_PROGRESS / 2 && !be.hasDuckBonus ? ParticleTypes.SMOKE : ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5,
                    3, 0.15, 0.1, 0.15, 0.02);
            be.setChanged();
        }

        if (be.progress >= MAX_PROGRESS) {
            float buggyChance = be.hasDuckBonus ? 0.15F : 0.45F;
            boolean isBuggy = level.random.nextFloat() < buggyChance;

            ItemStack result = new ItemStack(isBuggy
                    ? ModItems.FLASH_DRIVE_BUGGY.get()
                    : ModItems.FLASH_DRIVE_CLEAN.get());

            ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, result);
            drop.setDeltaMovement(0, 0.2, 0);
            level.addFreshEntity(drop);

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        isBuggy ? ParticleTypes.LARGE_SMOKE : ParticleTypes.HAPPY_VILLAGER,
                        pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5,
                        8, 0.2, 0.2, 0.2, 0.05);
            }

            level.playSound(null, pos,
                    isBuggy ? SoundEvents.ANVIL_LAND : SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.BLOCKS, isBuggy ? 0.5F : 1.0F, isBuggy ? 0.8F : 1.2F);

            be.isCompiling = false;
            be.progress = 0;
            be.hasDuckBonus = false;
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("IsCompiling", this.isCompiling);
        tag.putInt("Progress", this.progress);
        tag.putBoolean("HasDuckBonus", this.hasDuckBonus);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.isCompiling = tag.getBoolean("IsCompiling");
        this.progress = tag.getInt("Progress");
        this.hasDuckBonus = tag.getBoolean("HasDuckBonus");
    }
}
