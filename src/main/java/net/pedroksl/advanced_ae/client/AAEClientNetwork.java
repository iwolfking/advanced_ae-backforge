package net.pedroksl.advanced_ae.client;

import java.util.function.Consumer;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.pedroksl.advanced_ae.network.AddonPacket;

public final class AAEClientNetwork {
    private static final Logger LOG = LogUtils.getLogger();

    private AAEClientNetwork() {}

    public static Consumer<AddonPacket> createClientHandler() {
        return AAEClientNetwork::onPacketData;
    }

    private static void onPacketData(AddonPacket packet) {
        try {
            packet.clientPacketData(Minecraft.getInstance().player);
        } catch (final IllegalArgumentException e) {
            LOG.error("Failed handling packet", e);
        }
    }

    public static void sendToServer(Packet<?> packet) {
        assert Minecraft.getInstance().getConnection() != null;
        Minecraft.getInstance().getConnection().send(packet);
    }
}
