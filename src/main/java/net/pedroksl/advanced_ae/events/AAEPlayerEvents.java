package net.pedroksl.advanced_ae.events;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.pedroksl.advanced_ae.common.Addons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.pedroksl.advanced_ae.common.definitions.AAENbt;
import net.pedroksl.advanced_ae.common.items.armors.*;
import net.pedroksl.advanced_ae.common.items.upgrades.UpgradeType;
import net.pedroksl.advanced_ae.network.AAENetworkHandler;
import net.pedroksl.advanced_ae.network.packet.ItemTrackingPacket;

public class AAEPlayerEvents {
    public static final String NO_KEY_DATA = "aae$nokey";
    public static final String UP_KEY_DATA = "aae$upkey";
    public static final String DOWN_KEY_DATA = "aae$downkey";

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(AAEPlayerEvents::breakSpeed);
        MinecraftForge.EVENT_BUS.addListener(AAEPlayerEvents::playerTickStart);
        MinecraftForge.EVENT_BUS.addListener(AAEPlayerEvents::onStartTracking);
        MinecraftForge.EVENT_BUS.addListener(AAEPlayerEvents::onLivingHurt);
    }

    @SuppressWarnings("deprecation")
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = (Player) event.getEntity();
        if (!player.isOnGround()) {
            if (true) {
                ItemStack armor = player.getItemBySlot(EquipmentSlot.CHEST);
                if (armor.getItem() instanceof QuantumChestplate) {
                    var newValue = Math.min(Float.MAX_VALUE, event.getOriginalSpeed() * 5);
                    event.setNewSpeed(newValue);
                }
            }
        } else if (player.isEyeInFluid(FluidTags.WATER)) {
            ItemStack armor = player.getItemBySlot(EquipmentSlot.CHEST);
            if (armor.getItem() instanceof QuantumChestplate) {
                var att = player.getAttribute(ForgeMod.SWIM_SPEED.get());
                if (att != null) {
                    var value = (float) att.getValue();
                    if (value < 1) {
                        event.setNewSpeed(event.getOriginalSpeed() / value);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);

        if (chestplate.getItem() instanceof QuantumChestplate quantumChestplate
                && quantumChestplate.isUpgradeEnabledAndPowered(
                chestplate, UpgradeType.LAVA_IMMUNITY)) {

            if (event.getSource().isFire()) {
                player.clearFire();
                event.setCanceled(true);
            }
        }
    }

    public static void playerTickStart(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (event.player.level.isClientSide) return;
        Player player = event.player;

        if (false && player.getPersistentData().getBoolean("aaeFlightCard")) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getPersistentData().remove("aaeFlightCard");
            player.onUpdateAbilities();
        }

        var nv = player.getEffect(MobEffects.NIGHT_VISION);
        var wb = player.getEffect(MobEffects.WATER_BREATHING);
        var jh = player.getEffect(MobEffects.JUMP);

        ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof QuantumHelmet helmet) {
                if (helmet.isUpgradeEnabledAndPowered(stack, UpgradeType.NIGHT_VISION)) {
                    if (nv == null || nv.getDuration() < 210) {
                        stack.getOrCreateTag().putBoolean(AAENbt.NIGHT_VISION_ACTIVATED, true);
                        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 210, 0, false, false, false));
                        helmet.consumeEnergy(player, stack, UpgradeType.NIGHT_VISION);
                    }
                }

                if (helmet.isUpgradeEnabledAndPowered(stack, UpgradeType.WATER_BREATHING)) {
                    if (wb == null || wb.getDuration() < 210) {
                        stack.getOrCreateTag().putBoolean(AAENbt.WATER_BREATHING_ACTIVATED, true);
                        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 210, 0, false, false, false));
                        helmet.consumeEnergy(player, stack, UpgradeType.WATER_BREATHING);
                    }
                }
            }

            if (stack.getOrCreateTag().getBoolean(AAENbt.NIGHT_VISION_ACTIVATED)) {
                if (nv != null && nv.getDuration() < 210) {
                    player.removeEffect(MobEffects.NIGHT_VISION);
                    stack.removeTagKey(AAENbt.NIGHT_VISION_ACTIVATED);
                }
            }

            if (stack.getOrCreateTag().getBoolean(AAENbt.WATER_BREATHING_ACTIVATED)) {
                if (wb != null && wb.getDuration() < 210) {
                    player.removeEffect(MobEffects.WATER_BREATHING);
                    stack.removeTagKey(AAENbt.WATER_BREATHING_ACTIVATED);
                }
            }
        }

        ItemStack bootStack = player.getItemBySlot(EquipmentSlot.FEET);
        if (bootStack.getItem() instanceof QuantumBoots boots) {
            if (boots.isUpgradeEnabledAndPowered(bootStack, UpgradeType.JUMP_HEIGHT)) {
                if (jh == null || jh.getDuration() < 210) {
                    bootStack.getOrCreateTag().putBoolean(AAENbt.JUMP_HEIGHT_ACTIVATED, true);
                    player.addEffect(new MobEffectInstance(
                            MobEffects.JUMP, 210, 1, false, false, false));
                    boots.consumeEnergy(player, bootStack, UpgradeType.JUMP_HEIGHT);
                }
            }

            if (bootStack.getOrCreateTag().getBoolean(AAENbt.JUMP_HEIGHT_ACTIVATED)) {
                if (jh != null && jh.getDuration() < 210) {
                    player.removeEffect(MobEffects.JUMP);
                    bootStack.removeTagKey(AAENbt.JUMP_HEIGHT_ACTIVATED);
                }
            }
            var upgrade = UpgradeType.FLIGHT_DRIFT;
            if (player.getAbilities().flying && boots.isUpgradeEnabledAndPowered(bootStack, upgrade)) {
                if (player.getPersistentData().getBoolean(NO_KEY_DATA)) {
                    var motion = player.getDeltaMovement();
                    if (motion.x != 0 || motion.z != 0) {
                        var value = boots.getUpgradeValue(bootStack, upgrade, 100) / 100f;
                        player.setDeltaMovement(motion.x * value, motion.y, motion.z * value);
                    }
                }
            }
        }
        var upKey = player.getPersistentData().getBoolean(UP_KEY_DATA);
        var downKey = player.getPersistentData().getBoolean(DOWN_KEY_DATA);
        if (upKey != downKey) {
            ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestStack.getItem() instanceof QuantumChestplate chest) {
                var upgrade = UpgradeType.FLIGHT;
                if (player.getAbilities().flying && chest.isUpgradeEnabledAndPowered(chestStack, upgrade)) {
                    var value = upgrade.getSettings().multiplier * chest.getUpgradeValue(chestStack, upgrade, 0) / 35f;
                    var direction = upKey ? 1 : -1;
                    player.moveRelative(value, new Vec3(0, direction, 0));
                }
            }
        }
    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer
                && event.getTarget() instanceof ItemEntity item) {
            AAENetworkHandler.INSTANCE.sendTo(new ItemTrackingPacket(item), serverPlayer);
        }
    }
}
