package net.pedroksl.advanced_ae.registry.helpers;

import java.util.function.Supplier;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.pedroksl.advanced_ae.AdvancedAE;
import net.pedroksl.advanced_ae.api.IDirectionalOutputHost;
import net.pedroksl.advanced_ae.gui.OutputDirectionMenu;
import net.pedroksl.advanced_ae.gui.SetAmountMenu;

import appeng.api.storage.ISubMenuHost;
import appeng.menu.AEBaseMenu;
import appeng.menu.implementations.MenuTypeBuilder;

/**
 * <p>Lib provided menu set.</p>
 * This class contains some useful general menus.
 */
public class LibMenus {

    public static final LibMenus INSTANCE = new LibMenus();

    public static Supplier<MenuType<OutputDirectionMenu>> OUTPUT_DIRECTION;
    public static Supplier<MenuType<SetAmountMenu>> SET_AMOUNT;

    private LibMenus() {

    }

    public void register(IEventBus eventBus) {
        eventBus.addGenericListener(MenuType.class, this::onRegisterMenus);
    }

    private void onRegisterMenus(RegistryEvent.Register<MenuType<?>> event) {
        MenuType<OutputDirectionMenu> outputDirectionMenuType =
                MenuTypeBuilder.create(OutputDirectionMenu::new, IDirectionalOutputHost.class)
                        .build("output_direction");
        event.getRegistry().register(outputDirectionMenuType);
        OUTPUT_DIRECTION = () -> outputDirectionMenuType;

        MenuType<SetAmountMenu> setAmountMenuType =
                MenuTypeBuilder.create((MenuTypeBuilder.MenuFactory<SetAmountMenu, ISubMenuHost>) SetAmountMenu::new, ISubMenuHost.class)
                        .build("set_amount");
        event.getRegistry().register(setAmountMenuType);
        SET_AMOUNT = () -> setAmountMenuType;
    }
}