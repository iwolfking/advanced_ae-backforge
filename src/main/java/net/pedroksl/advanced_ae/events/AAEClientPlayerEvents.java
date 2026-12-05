package net.pedroksl.advanced_ae.events;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.pedroksl.advanced_ae.common.items.armors.QuantumBoots;
import net.pedroksl.advanced_ae.common.items.armors.QuantumChestplate;
import net.pedroksl.advanced_ae.common.items.armors.QuantumHelmet;
import net.pedroksl.advanced_ae.common.items.armors.QuantumLeggings;
import net.pedroksl.advanced_ae.common.items.upgrades.UpgradeType;
import net.pedroksl.advanced_ae.network.AAENetworkHandler;
import net.pedroksl.advanced_ae.network.packet.KeysPressedPacket;

@OnlyIn(Dist.CLIENT)
public class AAEClientPlayerEvents {

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(AAEClientPlayerEvents::playerRender);
        MinecraftForge.EVENT_BUS.addListener(AAEClientPlayerEvents::playerTickEnd);
    }

    public static void playerTickEnd(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        if (!(player instanceof ServerPlayer)) {
            ItemStack bootStack = player.getItemBySlot(EquipmentSlot.FEET);
            if (bootStack.getItem() instanceof QuantumBoots boots) {
                if (boots.isUpgradeEnabledAndPowered(bootStack, UpgradeType.FLIGHT_DRIFT)) {
                    var options = Minecraft.getInstance().options;
                    var noKey = !options.keyUp.isDown()
                            && !options.keyRight.isDown()
                            && !options.keyDown.isDown()
                            && !options.keyLeft.isDown();
                    if (player.getPersistentData().getBoolean(AAEPlayerEvents.NO_KEY_DATA) != noKey) {
                        AAENetworkHandler.INSTANCE.sendToServer(
                                new KeysPressedPacket(AAEPlayerEvents.NO_KEY_DATA, noKey));
                        player.getPersistentData().putBoolean(AAEPlayerEvents.NO_KEY_DATA, noKey);
                    }
                }
            }

            ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestStack.getItem() instanceof QuantumChestplate) {
                var options = Minecraft.getInstance().options;
                var downKey = options.keyShift.isDown();
                if (player.getPersistentData().getBoolean(AAEPlayerEvents.DOWN_KEY_DATA) != downKey) {
                    AAENetworkHandler.INSTANCE.sendToServer(
                            new KeysPressedPacket(AAEPlayerEvents.DOWN_KEY_DATA, downKey));
                    player.getPersistentData().putBoolean(AAEPlayerEvents.DOWN_KEY_DATA, downKey);
                }

                var upKey = options.keyJump.isDown();
                if (player.getPersistentData().getBoolean(AAEPlayerEvents.UP_KEY_DATA) != upKey) {
                    AAENetworkHandler.INSTANCE.sendToServer(
                            new KeysPressedPacket(AAEPlayerEvents.UP_KEY_DATA, upKey));
                    player.getPersistentData().putBoolean(AAEPlayerEvents.UP_KEY_DATA, upKey);
                }
            }
        }
    }

    public static void playerRender(RenderPlayerEvent.Pre event) {
        Player player = (Player) event.getEntity();

        if (!(player instanceof ServerPlayer)) {
            var renderer = event.getRenderer();
            var model = renderer.getModel();

            ItemStack helmetStack = player.getItemBySlot(EquipmentSlot.HEAD);
            if (helmetStack.getItem() instanceof QuantumHelmet) {
                model.hat.visible = false;
            }

            ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestStack.getItem() instanceof QuantumChestplate) {
                model.leftSleeve.visible = false;
                model.rightSleeve.visible = false;
                model.jacket.visible = false;

                model.leftArm.visible = false;
                model.rightArm.visible = false;
            }

            ItemStack leggingsStack = player.getItemBySlot(EquipmentSlot.LEGS);
            ItemStack bootsStack = player.getItemBySlot(EquipmentSlot.FEET);
            if (leggingsStack.getItem() instanceof QuantumLeggings) {
                model.leftPants.visible = false;
                model.rightPants.visible = false;

                if (bootsStack.getItem() instanceof QuantumBoots) {
                    model.leftLeg.visible = false;
                    model.rightLeg.visible = false;
                }
            }
        }
    }
}
