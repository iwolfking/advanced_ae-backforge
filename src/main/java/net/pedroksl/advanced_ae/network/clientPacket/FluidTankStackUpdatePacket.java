package net.pedroksl.advanced_ae.network.clientPacket;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

/**
 * Class used to define a packet used to update the client's fluid tank slot with
 * the appropriate amount of fluid.
 */
public class FluidTankStackUpdatePacket extends AddonPacket {

    private final int index;
    private final FluidStack stack;

    /**
     * Constructs the packet from data in the stream.
     * @param stream The data stream.
     */
    public FluidTankStackUpdatePacket(FriendlyByteBuf stream) {
        this.index = stream.readInt();
        this.stack = stream.readFluidStack();
    }

    /**
     * Constructs the packet to send to the stream.
     * @param index The tank slot index.
     * @param stack The tank's current {@link FluidStack}.
     */
    public FluidTankStackUpdatePacket(int index, FluidStack stack) {
        this.index = index;
        this.stack = stack;
    }

    @Override
    protected void write(FriendlyByteBuf stream) {
        stream.writeInt(index);
        stream.writeFluidStack(stack);
    }

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> AAEClientPacketHandlers.handleFluidTankStackUpdate(player, index, stack));
    }
}
