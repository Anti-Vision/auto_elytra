package io.av.autoelytra.neoforge.client;

import io.av.autoelytra.common.AutoElytraController;
import io.av.autoelytra.neoforge.AutoElytraConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class AutoElytraClient {
    private static final KeyMapping.Category KEY_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autoelytra", "generic"));
    private static KeyMapping toggleKey;

    private AutoElytraClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AutoElytraClient::registerKeys);
        NeoForge.EVENT_BUS.addListener(AutoElytraClient::onEndClientTick);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        toggleKey = new KeyMapping("autoelytra.keybind", 0, KEY_CATEGORY);
        event.register(toggleKey);
    }

    private static void onEndClientTick(ClientTickEvent.Post event) {
        if (toggleKey != null) {
            AutoElytraController.tick(Minecraft.getInstance(), toggleKey,
                    AutoElytraConfig.startEnabled(),
                    AutoElytraConfig.swapToChestplateOnLand(),
                    AutoElytraConfig.doubleJumpWindowTicks());
        }
    }
}
