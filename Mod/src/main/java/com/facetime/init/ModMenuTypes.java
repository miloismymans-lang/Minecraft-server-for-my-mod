package com.facetime.init;

import com.facetime.FacetimeMod;
import com.facetime.menu.PhoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = 
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, FacetimeMod.MODID);

    public static final RegistryObject<MenuType<PhoneMenu>> PHONE_MENU = 
        MENU_TYPES.register("phone_menu",
            () -> IForgeMenuType.create((containerId, inventory, data) -> 
                new PhoneMenu(containerId, inventory)));
}
