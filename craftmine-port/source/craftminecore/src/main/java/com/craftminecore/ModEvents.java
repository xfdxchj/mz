package com.craftminecore;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.stats.Stats;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class ModEvents {
    private ModEvents() {
    }

    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        if (!(mob instanceof Enemy)) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        if (!level.isMine()) {
            return;
        }
        int entered = level.serverLevelData.getLevelCount();
        if (entered <= 0) {
            return;
        }
        double factor = 1.0D + 0.1D * entered;
        scale(mob, Attributes.MAX_HEALTH, factor);
        scale(mob, Attributes.ATTACK_DAMAGE, factor);
        mob.setHealth(mob.getMaxHealth());
        int monsterLevel = MonsterLevels.roll(mob.getRandom(), entered);
        MonsterAffixes.assign(mob, monsterLevel);
    }

    private static void scale(Mob mob, Holder<Attribute> attribute, double factor) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(instance.getBaseValue() * factor);
        }
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.ENDER_CHEST)) {
            return;
        }
        if (!ModUnlocks.isActive(player, ModUnlocks.ENDER_CHEST)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> ChestMenu.threeRows(id, inv, p.getEnderChestInventory()),
                Component.translatable("container.enderchest")));
        player.awardStat(Stats.OPEN_ENDERCHEST);
    }
}
