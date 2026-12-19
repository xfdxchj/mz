package com.craftminecore;

import com.craftminecore.api.CraftmineCoreApi;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(CraftmineCore.MODID)
public class CraftmineCore {
    public static final String MODID = "craftminecore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CraftmineCore(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(ModUnlocks::onRegister);
        modEventBus.addListener(CraftmineCoreApi::onRegister);
        modEventBus.addListener(ModWorldEffects::onRegister);
        NeoForge.EVENT_BUS.addListener(ModEvents::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(ModEvents::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(MonsterAffixes::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(MonsterAffixes::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(MonsterAffixes::onDamagePost);
        NeoForge.EVENT_BUS.addListener(MonsterAffixes::onKnockback);
    }
}
