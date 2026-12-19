package com.craftminecore;

import com.craftminecore.mixin.PlayerUnlockBuilderInvoker;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class ModUnlocks {
    private ModUnlocks() {
    }

    public static Holder<PlayerUnlock> ENDER_CHEST;
    public static Holder<PlayerUnlock> INFINITE_NIGHT_VISION;
    public static Holder<PlayerUnlock> INFINITE_WATER_BREATHING;
    public static Holder<PlayerUnlock> INFINITE_FIRE_RESISTANCE;
    public static Holder<PlayerUnlock> INFINITE_REGENERATION;
    public static Holder<PlayerUnlock> STRENGTH_1;
    public static Holder<PlayerUnlock> STRENGTH_2;
    public static Holder<PlayerUnlock> SPEED_1;
    public static Holder<PlayerUnlock> SPEED_2;
    public static Holder<PlayerUnlock> RESISTANCE_1;
    public static Holder<PlayerUnlock> RESISTANCE_2;
    public static Holder<PlayerUnlock> JUMP_BOOST_1;
    public static Holder<PlayerUnlock> JUMP_BOOST_2;
    public static Holder<PlayerUnlock> ABSORPTION_1;
    public static Holder<PlayerUnlock> ABSORPTION_2;

    public static final Map<Holder<PlayerUnlock>, Holder<MobEffect>> EFFECTS = new LinkedHashMap<>();

    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.PLAYER_UNLOCK)) {
            return;
        }

        ENDER_CHEST = register(event, "core_ender_chest",
                PlayerUnlock.child("core_ender_chest", PlayerUnlocks.EXPLORATION)
                        .withIcon(Items.ENDER_CHEST)
                        .withPrice(15)
                        .givesItemInMine(Items.ENDER_CHEST));

        INFINITE_NIGHT_VISION = register(event, "core_infinite_night_vision",
                PlayerUnlock.child("core_infinite_night_vision", PlayerUnlocks.EXPLORATION)
                        .withIcon(Items.EXIT_EYE)
                        .withPrice(30)
                        .givesEffectInMine(MobEffects.NIGHT_VISION, -1));
        EFFECTS.put(INFINITE_NIGHT_VISION, MobEffects.NIGHT_VISION);

        INFINITE_WATER_BREATHING = register(event, "core_infinite_water_breathing",
                PlayerUnlock.child("core_infinite_water_breathing", INFINITE_NIGHT_VISION)
                        .withIcon(Items.POTION)
                        .withPrice(40)
                        .givesEffectInMine(MobEffects.WATER_BREATHING, -1));
        EFFECTS.put(INFINITE_WATER_BREATHING, MobEffects.WATER_BREATHING);

        INFINITE_FIRE_RESISTANCE = register(event, "core_infinite_fire_resistance",
                PlayerUnlock.child("core_infinite_fire_resistance", INFINITE_WATER_BREATHING)
                        .withIcon(Items.BLAZE_POWDER)
                        .withPrice(60)
                        .givesEffectInMine(MobEffects.FIRE_RESISTANCE, -1));
        EFFECTS.put(INFINITE_FIRE_RESISTANCE, MobEffects.FIRE_RESISTANCE);

        INFINITE_REGENERATION = register(event, "core_infinite_regeneration",
                PlayerUnlock.child("core_infinite_regeneration", INFINITE_FIRE_RESISTANCE)
                        .withIcon(Items.GHAST_TEAR)
                        .withPrice(80)
                        .givesEffectInMine(MobEffects.REGENERATION, -1));
        EFFECTS.put(INFINITE_REGENERATION, MobEffects.REGENERATION);

        STRENGTH_1 = potion(event, "core_strength_1", PlayerUnlocks.EXPLORATION, Items.BLAZE_POWDER, 30, MobEffects.STRENGTH, 0);
        STRENGTH_2 = potion(event, "core_strength_2", STRENGTH_1, Items.BLAZE_POWDER, 60, MobEffects.STRENGTH, 1);
        SPEED_1 = potion(event, "core_speed_1", PlayerUnlocks.EXPLORATION, Items.SUGAR, 30, MobEffects.SPEED, 0);
        SPEED_2 = potion(event, "core_speed_2", SPEED_1, Items.SUGAR, 60, MobEffects.SPEED, 1);
        RESISTANCE_1 = potion(event, "core_resistance_1", PlayerUnlocks.EXPLORATION, Items.IRON_CHESTPLATE, 30, MobEffects.RESISTANCE, 0);
        RESISTANCE_2 = potion(event, "core_resistance_2", RESISTANCE_1, Items.IRON_CHESTPLATE, 60, MobEffects.RESISTANCE, 1);
        JUMP_BOOST_1 = potion(event, "core_jump_boost_1", PlayerUnlocks.EXPLORATION, Items.RABBIT_FOOT, 30, MobEffects.JUMP_BOOST, 0);
        JUMP_BOOST_2 = potion(event, "core_jump_boost_2", JUMP_BOOST_1, Items.RABBIT_FOOT, 60, MobEffects.JUMP_BOOST, 1);
        ABSORPTION_1 = potion(event, "core_absorption_1", PlayerUnlocks.EXPLORATION, Items.GOLDEN_APPLE, 30, MobEffects.ABSORPTION, 0);
        ABSORPTION_2 = potion(event, "core_absorption_2", ABSORPTION_1, Items.GOLDEN_APPLE, 60, MobEffects.ABSORPTION, 1);
    }

    private static Holder<PlayerUnlock> register(RegisterEvent event, String key, PlayerUnlock.Builder builder) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CraftmineCore.MODID, key);
        PlayerUnlock unlock = ((PlayerUnlockBuilderInvoker) (Object) builder).callBuild();
        event.register(Registries.PLAYER_UNLOCK, id, () -> unlock);
        return BuiltInRegistries.PLAYER_UNLOCK.get(id)
                .orElseThrow(() -> new IllegalStateException("Failed to register player unlock " + id));
    }

    private static Holder<PlayerUnlock> potion(RegisterEvent event, String key, Holder<PlayerUnlock> parent, Item icon,
            int price, Holder<MobEffect> effect, int amplifier) {
        Holder<PlayerUnlock> holder = register(event, key,
                PlayerUnlock.child(key, parent)
                        .withIcon(icon)
                        .withPrice(price)
                        .givesEffectInMine(effect, -1, amplifier));
        EFFECTS.put(holder, effect);
        return holder;
    }

    public static boolean isActive(ServerPlayer player, Holder<PlayerUnlock> holder) {
        return holder != null && player.isActive(holder);
    }

    public static void onDeactivated(ServerPlayer player, Holder<PlayerUnlock> holder) {
        Holder<MobEffect> effect = EFFECTS.get(holder);
        if (effect == null) {
            return;
        }
        player.removeEffect(effect);
        for (Map.Entry<Holder<PlayerUnlock>, Holder<MobEffect>> entry : EFFECTS.entrySet()) {
            if (entry.getValue().equals(effect) && !entry.getKey().equals(holder)
                    && isActive(player, entry.getKey())) {
                entry.getKey().value().onMineEnter().accept(player);
                break;
            }
        }
    }
}
