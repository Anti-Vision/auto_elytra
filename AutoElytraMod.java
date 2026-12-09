package io.av.autoelytra.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(AutoElytraMod.MOD_ID)
public final class AutoElytraMod {
    public static final String MOD_ID = "autoelytra";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AutoElytraMod(FMLJavaModLoadingContext context) {
        LOGGER.info("Auto Elytra Forge module initializing");
        context.registerDisplayTest(IExtensionPoint.DisplayTest.IGNORE_SERVER_VERSION);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            context.registerConfig(ModConfig.Type.CLIENT, AutoElytraConfig.SPEC);
            AutoElytraClient.init();
        }
    }
}
