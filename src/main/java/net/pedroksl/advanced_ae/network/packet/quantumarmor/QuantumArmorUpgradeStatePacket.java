package net.pedroksl.advanced_ae.network.packet.quantumarmor;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

public class QuantumArmorUpgradeStatePacket extends AddonPacket {

    private final int selectedIndex;
    private final ItemStack stack;

    public QuantumArmorUpgradeStatePacket(FriendlyByteBuf stream) {
        selectedIndex = stream.readInt();

        stack = stream.readItem();
    }

    public QuantumArmorUpgradeStatePacket(int selectedIndex, ItemStack stack) {
        this.selectedIndex = selectedIndex;
        this.stack = stack;
    }

    @Override
    public void write(FriendlyByteBuf stream) {
        stream.writeInt(selectedIndex);

        stream.writeItem(stack);
    }

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> AAEClientPacketHandlers.handleQuantumArmorUpgradeState(selectedIndex, stack));
    }
}
