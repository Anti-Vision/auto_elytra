package io.av.autoelytra.forge;

import io.av.autoelytra.common.AutoElytraController;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class AutoElytraClient {
    private static KeyMapping toggleKey;

    private AutoElytraClient() {}

    public static void init() {
        RegisterKeyMappingsEvent.BUS.addListener(AutoElytraClient::registerKeys);
        TickEvent.ClientTickEvent.Post.BUS.addListener(
                event -> onEndClientTick(Minecraft.getInstance()));
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping("autoelytra.keybind", 0, KeyCategory.INSTANCE);
        event.register(toggleKey);
    }

    private static void onEndClientTick(Minecraft minecraft) {
        if (toggleKey != null) {
            AutoElytraController.tick(minecraft, toggleKey,
                    AutoElytraConfig.startEnabled(),
                    AutoElytraConfig.swapToChestplateOnLand(),
                    AutoElytraConfig.doubleJumpWindowTicks());
        }
    }

    private static final class KeyCategory {
        private static final KeyMapping.Category INSTANCE =
                KeyMapping.Category.register(
                        Identifier.fromNamespaceAndPath("autoelytra", "generic"));
    }
}
