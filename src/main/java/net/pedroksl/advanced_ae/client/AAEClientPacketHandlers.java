package net.pedroksl.advanced_ae.client;

import java.util.LinkedHashMap;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2BooleanMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.pedroksl.advanced_ae.api.IFluidTankScreen;
import net.pedroksl.advanced_ae.client.gui.AdvPatternEncoderScreen;
import net.pedroksl.advanced_ae.client.gui.QuantumArmorConfigScreen;
import net.pedroksl.advanced_ae.client.gui.QuantumCrafterConfigPatternScreen;
import net.pedroksl.advanced_ae.client.gui.QuantumCrafterScreen;
import net.pedroksl.advanced_ae.client.gui.QuantumCrafterTermScreen;
import net.pedroksl.advanced_ae.gui.ReactionChamberMenu;

import appeng.api.stacks.AEKey;

public final class AAEClientPacketHandlers {
    private AAEClientPacketHandlers() {}

    public static void handleFluidTankAudio(boolean isInsert) {
        if (Minecraft.getInstance().screen instanceof IFluidTankScreen screen) {
            screen.playDownSound(isInsert);
        }
    }

    public static void handleFluidTankStackUpdate(Player player, int index, FluidStack stack) {
        Minecraft.getInstance().execute(() -> {
            if (player.containerMenu instanceof ReactionChamberMenu menu) {
                menu.setClientFluid(index, stack);
            }
            if (Minecraft.getInstance().screen instanceof IFluidTankScreen screen) {
                screen.updateFluidTankContents(index, stack);
            }
        });
    }

    public static void handleAdvPatternEncoder(LinkedHashMap<AEKey, Direction> dirMap) {
        if (Minecraft.getInstance().screen instanceof AdvPatternEncoderScreen encoderGui) {
            encoderGui.update(dirMap);
        }
    }

    public static void handleClearQuantumCrafterTerminal() {
        if (Minecraft.getInstance().screen instanceof QuantumCrafterTermScreen<?> screen) {
            screen.clear();
        }
    }

    public static void handlePatternConfigServerUpdate(
            LinkedHashMap<AEKey, Long> inputs, Pair<AEKey, Long> output) {
        if (Minecraft.getInstance().screen instanceof QuantumCrafterConfigPatternScreen screen) {
            screen.update(inputs, output);
        }
    }

    public static void handlePatternsUpdate(List<Boolean> invalidPatterns, List<Boolean> enabledPatterns) {
        if (Minecraft.getInstance().screen instanceof QuantumCrafterScreen screen) {
            screen.updateInvalidButtons(invalidPatterns);
            screen.updateEnabledButtons(enabledPatterns);
        }
    }

    public static void handleQuantumCrafterTerminal(
            boolean fullUpdate,
            long inventoryId,
            long sortBy,
            int inventorySize,
            Int2ObjectMap<ItemStack> slots,
            Int2BooleanMap enabledArray,
            Int2BooleanMap invalidArray) {
        if (Minecraft.getInstance().screen instanceof QuantumCrafterTermScreen<?> screen) {
            if (fullUpdate) {
                screen.postFullUpdate(inventoryId, sortBy, inventorySize, slots, enabledArray, invalidArray);
            } else {
                screen.postIncrementalUpdate(inventoryId, slots, enabledArray, invalidArray);
            }
        }
    }

    public static void handleQuantumArmorUpgradeState(int selectedIndex, ItemStack stack) {
        if (Minecraft.getInstance().screen instanceof QuantumArmorConfigScreen screen) {
            screen.refreshList(selectedIndex, stack);
        }
    }
}
