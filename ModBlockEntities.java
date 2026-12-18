package com.devcraft.mod.block.entity;

import com.devcraft.mod.DevCraftMod;
import com.devcraft.mod.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DevCraftMod.MODID);

    public static final RegistryObject<BlockEntityType<LaptopBlockEntity>> LAPTOP_BE =
            BLOCK_ENTITIES.register("laptop_be", () ->
                    BlockEntityType.Builder.of(LaptopBlockEntity::new, ModBlocks.LAPTOP.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
