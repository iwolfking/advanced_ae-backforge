package net.pedroksl.advanced_ae.network.clientPacket;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

/**
 * Class used to define the packet used to tell the client to trigger sound from a fluid tank slot interaction.
 */
public class FluidTankClientAudioPacket extends AddonPacket {

    private final boolean isInsert;

    /**
     * Constructs the packet from data in the stream.
     * @param stream The data stream.
     */
    public FluidTankClientAudioPacket(FriendlyByteBuf stream) {
        this.isInsert = stream.readBoolean();
    }

    /**
     * Constructs the packet to send to the stream.
     * @param isInsert Defines if the sound to be played is of an insertion or extraction.
     */
    public FluidTankClientAudioPacket(boolean isInsert) {
        this.isInsert = isInsert;
    }

    @Override
    protected void write(FriendlyByteBuf stream) {
        stream.writeBoolean(isInsert);
    }

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AAEClientPacketHandlers.handleFluidTankAudio(isInsert));
    }
}
