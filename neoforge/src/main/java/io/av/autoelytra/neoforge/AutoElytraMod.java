package io.av.autoelytra.neoforge;

import io.av.autoelytra.neoforge.client.AutoElytraClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(AutoElytraMod.MOD_ID)
public final class AutoElytraMod {
    public static final String MOD_ID = "autoelytra";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AutoElytraMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Auto Elytra NeoForge module initializing");
        modContainer.registerConfig(ModConfig.Type.CLIENT, AutoElytraConfig.SPEC);
        AutoElytraClient.init(modEventBus);
    }
}
