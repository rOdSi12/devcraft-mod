package com.devcraft.mod;

import com.devcraft.mod.block.ModBlocks;
import com.devcraft.mod.block.entity.ModBlockEntities;
import com.devcraft.mod.item.ModItems;
import com.devcraft.mod.network.ModMessages;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(DevCraftMod.MODID)
public class DevCraftMod {
    public static final String MODID = "devcraft";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> DEVCRAFT_TAB = CREATIVE_MODE_TABS.register("devcraft_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.devcraft"))
                    .icon(() -> new ItemStack(ModItems.COFFEE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.LAPTOP.get());
                        output.accept(ModBlocks.WHILE_LOOP_TRAP.get());
                        output.accept(ModItems.COFFEE.get());
                        output.accept(ModItems.RUBBER_DUCK.get());
                        output.accept(ModItems.MECHANICAL_KEYBOARD.get());
                        output.accept(ModItems.FLASH_DRIVE_EMPTY.get());
                        output.accept(ModItems.FLASH_DRIVE_CLEAN.get());
                        output.accept(ModItems.FLASH_DRIVE_BUGGY.get());
                        output.accept(ModItems.MEMORY_LEAK.get());
                        output.accept(ModItems.GARBAGE_OBJECT.get());
                        output.accept(ModItems.GARBAGE_COLLECTOR.get());
                        output.accept(ModItems.BSOD_USB.get());
                    })
                    .build());

    public DevCraftMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }
}
