package net.pedroksl.advanced_ae.network.packet;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

public class PatternsUpdatePacket extends AddonPacket {
    private final List<Boolean> invalidPatterns;
    private final List<Boolean> enabledPatterns;

    public PatternsUpdatePacket(FriendlyByteBuf stream) {
        List<Boolean> invalidList = new ArrayList<>();
        List<Boolean> enabledList = new ArrayList<>();

        var size = stream.readInt();
        for (var x = 0; x < size; x++) {
            invalidList.add(stream.readBoolean());
        }

        size = stream.readInt();
        for (var x = 0; x < size; x++) {
            enabledList.add(stream.readBoolean());
        }

        this.invalidPatterns = invalidList;
        this.enabledPatterns = enabledList;
    }

    public PatternsUpdatePacket(List<Boolean> invalidPatterns, List<Boolean> enabledPatterns) {
        this.invalidPatterns = invalidPatterns;
        this.enabledPatterns = enabledPatterns;
    }

    @Override
    public void write(FriendlyByteBuf stream) {
        stream.writeInt(this.invalidPatterns.size());
        for (var entry : this.invalidPatterns) {
            stream.writeBoolean(entry);
        }

        stream.writeInt(this.enabledPatterns.size());
        for (var entry : this.enabledPatterns) {
            stream.writeBoolean(entry);
        }
    }

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> AAEClientPacketHandlers.handlePatternsUpdate(this.invalidPatterns, this.enabledPatterns));
    }
}
