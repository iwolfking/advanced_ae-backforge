package net.pedroksl.advanced_ae;

import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.pedroksl.advanced_ae.client.AAEClientFactory;

@Mod(AdvancedAE.MOD_ID)
public class AAEBootstrap {
    public AAEBootstrap() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        DistExecutor.unsafeRunForDist(
                () -> () -> AAEClientFactory.create(modEventBus),
                () -> AdvancedAE::new
        );
    }
}