package io.av.autoelytra.forge;

import net.minecraftforge.common.ForgeConfigSpec;

public final class AutoElytraConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue START_ENABLED;
    public static final ForgeConfigSpec.BooleanValue SWAP_TO_CHESTPLATE_ON_LAND;
    public static final ForgeConfigSpec.IntValue DOUBLE_JUMP_WINDOW_TICKS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Auto Elytra settings").push("general");
        START_ENABLED = builder.comment("Start every game session with auto swapping enabled.")
                .define("startEnabled", true);
        SWAP_TO_CHESTPLATE_ON_LAND = builder
                .comment("Put the best chestplate back on as soon as you touch the ground.")
                .define("swapToChestplateOnLand", true);
        DOUBLE_JUMP_WINDOW_TICKS = builder
                .comment("How many ticks the second jump press still counts as a double jump.")
                .defineInRange("doubleJumpWindowTicks", 7, 1, 40);
        builder.pop();
        SPEC = builder.build();
    }

    private AutoElytraConfig() {}

    public static boolean startEnabled() {
        return SPEC.isLoaded() ? START_ENABLED.get() : true;
    }

    public static boolean swapToChestplateOnLand() {
        return SPEC.isLoaded() ? SWAP_TO_CHESTPLATE_ON_LAND.get() : true;
    }

    public static int doubleJumpWindowTicks() {
        return SPEC.isLoaded() ? DOUBLE_JUMP_WINDOW_TICKS.get() : 7;
    }
}
