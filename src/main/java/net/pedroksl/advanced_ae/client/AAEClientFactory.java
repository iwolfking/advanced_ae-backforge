package net.pedroksl.advanced_ae.client;

import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.pedroksl.advanced_ae.AdvancedAE;

public final class AAEClientFactory {
    private AAEClientFactory() {}

    public static AdvancedAE create(IEventBus modEventBus) {
        return new AAEClient(modEventBus);
    }

    public static Consumer<String> hotkeyRegistrar() {
        return AAEHotkeys.INSTANCE::registerHotkey;
    }

    @Nullable
    public static MutableComponent getHotkeyDisplayName(String id) {
        var hotkey = AAEHotkeys.INSTANCE.getHotkeyMapping(id);
        return hotkey != null ? hotkey.mapping().getTranslatedKeyMessage().copy() : null;
    }
}
