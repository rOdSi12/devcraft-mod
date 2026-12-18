package com.devcraft.mod.item;

import com.devcraft.mod.DevCraftMod;
import net.minecraft.ChatFormatting;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DevCraftMod.MODID);

    public static final RegistryObject<Item> COFFEE = ITEMS.register("coffee",
            () -> new CoffeeItem(new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationMod(0.3f)
                            .alwaysEat()
                            .build())));

    public static final RegistryObject<Item> RUBBER_DUCK = ITEMS.register("rubber_duck",
            () -> new RubberDuckItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MECHANICAL_KEYBOARD = ITEMS.register("mechanical_keyboard",
            () -> new MechanicalKeyboardItem(Tiers.IRON, 2, -2.2f, new Item.Properties()));

    public static final RegistryObject<Item> MEMORY_LEAK = ITEMS.register("memory_leak",
            () -> new MemoryLeakItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GARBAGE_OBJECT = ITEMS.register("garbage_object",
            () -> new TooltipItem(new Item.Properties().stacksTo(1),
                    "Бесполезный мусор в ОЗУ. Очисти через Garbage Collector.", ChatFormatting.GRAY));

    public static final RegistryObject<Item> GARBAGE_COLLECTOR = ITEMS.register("garbage_collector",
            () -> new GarbageCollectorItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> FLASH_DRIVE_EMPTY = ITEMS.register("flash_drive_empty",
            () -> new TooltipItem(new Item.Properties().stacksTo(16),
                    "Кликни ПКМ по Ноуту с Авито (нужен 1 редстоун).", ChatFormatting.GRAY));

    public static final RegistryObject<Item> FLASH_DRIVE_CLEAN = ITEMS.register("flash_drive_clean",
            () -> new TooltipItem(new Item.Properties().stacksTo(16),
                    "Идеальный код. Даже Охота не нашел, к чему придраться.", ChatFormatting.GREEN));

    public static final RegistryObject<Item> FLASH_DRIVE_BUGGY = ITEMS.register("flash_drive_buggy",
            () -> new TooltipItem(new Item.Properties().stacksTo(16),
                    "Написано в 3 ночи на коленке. Одобрено Охотой.", ChatFormatting.RED));

    public static final RegistryObject<Item> BSOD_USB = ITEMS.register("bsod_usb",
            () -> new BsodUsbItem(new Item.Properties().stacksTo(4)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
