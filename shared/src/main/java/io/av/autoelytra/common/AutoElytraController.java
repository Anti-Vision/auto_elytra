package io.av.autoelytra.common;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.inventory.ContainerInput;

public final class AutoElytraController {
    private static boolean enabled = true;
    private static boolean configApplied;
    private static boolean shouldWearChestplatePreviousTick = true;
    private static boolean jumpWasDown;
    private static int doubleJumpTicksRemaining;

    private AutoElytraController() {}

    public static void tick(Minecraft minecraft, KeyMapping toggleKey,
                            boolean configuredStartEnabled,
                            boolean swapToChestplateOnLand,
                            int doubleJumpWindowTicks) {
        applyConfigOnce(minecraft, configuredStartEnabled);
        LocalPlayer player = minecraft.player;
        if (minecraft.level == null || player == null) {
            shouldWearChestplatePreviousTick = true;
            jumpWasDown = false;
            doubleJumpTicksRemaining = 0;
            return;
        }

        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            AutoElytraSettings.save(minecraft, enabled);
            player.sendSystemMessage(Component.translatable(
                    enabled ? "autoelytra.enabled" : "autoelytra.disabled"));
        }

        if (!enabled) {
            jumpWasDown = minecraft.options.keyJump.isDown();
            doubleJumpTicksRemaining = 0;
            return;
        }

        boolean shouldWearChestplate = player.onGround()
                || player.isInWater() || player.isInLava();

        if (swapToChestplateOnLand && shouldWearChestplate
                && !shouldWearChestplatePreviousTick
                && isElytra(player.getItemBySlot(EquipmentSlot.CHEST))) {
            tryWearChestplate(minecraft);
        }

        boolean jumpDown = minecraft.options.keyJump.isDown();
        boolean jumpPressed = jumpDown && !jumpWasDown;
        if (jumpPressed) {
            if (doubleJumpTicksRemaining > 0 && !shouldWearChestplate
                    && !player.isFallFlying() && !player.hasEffect(MobEffects.LEVITATION)) {
                tryWearElytra(minecraft);
                doubleJumpTicksRemaining = 0;
            } else {
                doubleJumpTicksRemaining = Math.max(1, doubleJumpWindowTicks);
            }
        } else if (doubleJumpTicksRemaining > 0) {
            doubleJumpTicksRemaining--;
        }

        jumpWasDown = jumpDown;
        shouldWearChestplatePreviousTick = shouldWearChestplate;
    }

    private static void applyConfigOnce(Minecraft minecraft, boolean startEnabled) {
        if (!configApplied) {
            configApplied = true;
            enabled = AutoElytraSettings.load(minecraft, startEnabled);
        }
    }

    private static void tryWearElytra(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || isElytra(player.getItemBySlot(EquipmentSlot.CHEST))) return;

        int bestSlot = findElytraSlots(player).stream()
                .max(Comparator.comparingInt(slot ->
                        getElytraScore(player, player.getInventory().getItem(slot))))
                .orElse(-1);
        if (bestSlot < 0) return;

        swap(bestSlot, minecraft);
        if (player.tryToStartFallFlying()) {
            player.connection.send(new ServerboundPlayerCommandPacket(
                    player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
    }

    private static void tryWearChestplate(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null) return;

        int bestSlot = findChestplateSlots(player).stream()
                .max(Comparator.comparingInt(slot ->
                        getChestplateScore(player, player.getInventory().getItem(slot))))
                .orElse(-1);
        if (bestSlot >= 0) swap(bestSlot, minecraft);
    }

    private static List<Integer> findElytraSlots(LocalPlayer player) {
        List<Integer> slots = new ArrayList<>();
        for (int slot : inventorySlots()) {
            if (isElytra(player.getInventory().getItem(slot))) slots.add(slot);
        }
        return slots;
    }

    private static List<Integer> findChestplateSlots(LocalPlayer player) {
        List<Integer> slots = new ArrayList<>();
        for (int slot : inventorySlots()) {
            ItemStack stack = player.getInventory().getItem(slot);
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (!stack.isEmpty() && equippable != null
                    && equippable.slot() == EquipmentSlot.CHEST
                    && !isElytra(stack)
                    && getEnchantmentLevel(player, Enchantments.BINDING_CURSE, stack) == 0) {
                slots.add(slot);
            }
        }
        return slots;
    }

    private static boolean isElytra(ItemStack stack) {
        return stack.has(DataComponents.GLIDER);
    }

    private static int getElytraScore(LocalPlayer player, ItemStack stack) {
        return getEnchantmentLevel(player, Enchantments.MENDING, stack) * 3
                + getEnchantmentLevel(player, Enchantments.UNBREAKING, stack) + 1;
    }

    private static int getChestplateScore(LocalPlayer player, ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double score = 1.0;
        score += modifiers.compute(Attributes.ARMOR, 0.0, EquipmentSlot.CHEST);
        score += modifiers.compute(Attributes.ARMOR_TOUGHNESS, 0.0, EquipmentSlot.CHEST);
        score += getEnchantmentLevel(player, Enchantments.PROTECTION, stack) * 2.0;
        score += getEnchantmentLevel(player, Enchantments.MENDING, stack) * 0.5;
        if (stack.has(DataComponents.CUSTOM_NAME)) score += 0.25;
        score += getEnchantmentLevel(player, Enchantments.UNBREAKING, stack) * 0.08;
        return (int) (score * 1000.0);
    }

    private static int getEnchantmentLevel(LocalPlayer player,
            ResourceKey<Enchantment> enchantmentKey, ItemStack stack) {
        Registry<Enchantment> registry = player.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT);
        Holder.Reference<Enchantment> enchantment = registry.getOrThrow(enchantmentKey);
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    private static void swap(int inventorySlot, Minecraft minecraft) {
        if (minecraft.player == null || minecraft.gameMode == null) return;
        int menuSlot = inventorySlot;
        if (menuSlot == 40) menuSlot = 45;
        else if (menuSlot < 9) menuSlot += 36;

        minecraft.gameMode.handleContainerInput(0, menuSlot, 0,
                ContainerInput.PICKUP, minecraft.player);
        minecraft.gameMode.handleContainerInput(0, 6, 0,
                ContainerInput.PICKUP, minecraft.player);
        minecraft.gameMode.handleContainerInput(0, menuSlot, 0,
                ContainerInput.PICKUP, minecraft.player);
    }

    private static int[] inventorySlots() {
        int[] slots = new int[37];
        for (int i = 0; i < 9; i++) slots[i] = 8 - i;
        for (int i = 9; i < 36; i++) slots[i] = 35 - (i - 9);
        slots[36] = 40;
        return slots;
    }
}
