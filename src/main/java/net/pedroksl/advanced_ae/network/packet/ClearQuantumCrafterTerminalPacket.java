package net.pedroksl.advanced_ae.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

public class ClearQuantumCrafterTerminalPacket extends AddonPacket {

    public ClearQuantumCrafterTerminalPacket(FriendlyByteBuf stream) {}

    public ClearQuantumCrafterTerminalPacket() {}

    public void write(FriendlyByteBuf data) {}

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> AAEClientPacketHandlers::handleClearQuantumCrafterTerminal);
    }
}
