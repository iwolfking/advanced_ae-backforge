package net.pedroksl.advanced_ae.network.packet;

import static appeng.api.stacks.AEKey.writeKey;

import java.util.LinkedHashMap;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.pedroksl.advanced_ae.client.AAEClientPacketHandlers;
import net.pedroksl.advanced_ae.network.AddonPacket;

import appeng.api.stacks.AEKey;

public class AdvPatternEncoderPacket extends AddonPacket {

    private final LinkedHashMap<AEKey, Direction> dirMap;

    public AdvPatternEncoderPacket(FriendlyByteBuf stream) {
        this.dirMap = new LinkedHashMap<>();

        int size = stream.readInt();
        for (var x = 0; x < size; x++) {
            AEKey key = AEKey.readKey(stream);
            Direction dir = stream.readBoolean() ? stream.readEnum(Direction.class) : null;
            dirMap.put(key, dir);
        }
    }

    public AdvPatternEncoderPacket(LinkedHashMap<AEKey, Direction> dirMap) {
        this.dirMap = dirMap;
    }

    public AdvPatternEncoderPacket() {
        this.dirMap = new LinkedHashMap<>();
    }

    @Override
    protected void write(FriendlyByteBuf stream) {
        stream.writeInt(dirMap.size());
        for (var entry : dirMap.entrySet()) {
            writeKey(stream, entry.getKey());
            Direction dir = entry.getValue();
            if (dir == null) {
                stream.writeBoolean(false);
            } else {
                stream.writeBoolean(true);
                stream.writeEnum(entry.getValue());
            }
        }
    }

    @Override
    public void clientPacketData(Player player) {
        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT, () -> () -> AAEClientPacketHandlers.handleAdvPatternEncoder(this.dirMap));
    }
}
