package com.craftminecore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

public final class MonsterAffixes {
    private MonsterAffixes() {
    }

    public static final String TAG_LEVEL = "craftminecore_level";
    public static final String TAG_AFFIX = "craftminecore_affix";
    public static final String TAG_REVIVE_USED = "craftminecore_revive_used";

    public static final String HASTE = "haste";
    public static final String TOUGH = "tough";
    public static final String REVIVE = "revive";
    public static final String SLOWING = "slowing";
    public static final String THORNS = "thorns";
    public static final String EXPLODE = "explode";
    public static final String LIFESTEAL = "lifesteal";
    public static final String BLINK = "blink";
    public static final String KNOCKBACK_IMMUNE = "knockback_immune";
    public static final String FIRE_ATTACK = "fire_attack";
    public static final String FROST_ATTACK = "frost_attack";
    public static final String KNOCKBACK_ATTACK = "knockback_attack";
    public static final String POISON_ATTACK = "poison_attack";
    public static final String WEAKNESS_ATTACK = "weakness_attack";
    public static final String BLIND_ATTACK = "blind_attack";
    public static final String WITHER_ATTACK = "wither_attack";
    public static final String HUNGER_ATTACK = "hunger_attack";
    public static final String REGENERATION = "regeneration";
    public static final String INVISIBILITY = "invisibility";
    public static final String LIGHTNING = "lightning";
    public static final String DEATH_SUMMON = "death_summon";
    public static final String RAGE = "rage";

    public static final List<String> AFFIXES = List.of(
            HASTE, TOUGH, REVIVE, SLOWING,
            THORNS, EXPLODE, LIFESTEAL, BLINK, KNOCKBACK_IMMUNE, FIRE_ATTACK, FROST_ATTACK,
            KNOCKBACK_ATTACK, POISON_ATTACK, WEAKNESS_ATTACK, BLIND_ATTACK, WITHER_ATTACK,
            HUNGER_ATTACK, REGENERATION, INVISIBILITY, LIGHTNING, DEATH_SUMMON, RAGE);

    private static final float AFFIX_CHANCE = 0.5F;
    private static final ResourceLocation HASTE_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(CraftmineCore.MODID, "affix_haste");

    public static int levelOf(Mob mob) {
        return mob.getPersistentData().getIntOr(TAG_LEVEL, 0);
    }

    public static List<String> affixesOf(Mob mob) {
        String raw = mob.getPersistentData().getStringOr(TAG_AFFIX, "");
        if (raw.isEmpty()) {
            return List.of();
        }
        return List.of(raw.split(","));
    }

    public static boolean hasAffix(Mob mob, String affix) {
        String raw = mob.getPersistentData().getStringOr(TAG_AFFIX, "");
        if (raw.isEmpty()) {
            return false;
        }
        for (String part : raw.split(",")) {
            if (part.equals(affix)) {
                return true;
            }
        }
        return false;
    }

    public static void assign(Mob mob, int level) {
        if (!(mob instanceof Enemy)) {
            return;
        }
        mob.getPersistentData().putInt(TAG_LEVEL, level);
        int maxAffixes = 1 + level / 5;
        List<String> pool = new ArrayList<>(AFFIXES);
        List<String> chosen = new ArrayList<>();
        for (int i = 0; i < maxAffixes && !pool.isEmpty(); i++) {
            if (mob.getRandom().nextFloat() < AFFIX_CHANCE) {
                chosen.add(pool.remove(mob.getRandom().nextInt(pool.size())));
            }
        }
        if (!chosen.isEmpty()) {
            mob.getPersistentData().putString(TAG_AFFIX, String.join(",", chosen));
        }
        applySpawnEffects(mob, chosen);
        applyName(mob, level, chosen);
    }

    private static void applySpawnEffects(Mob mob, List<String> affixes) {
        if (affixes.contains(HASTE)) {
            AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.addOrReplacePermanentModifier(new AttributeModifier(
                        HASTE_SPEED_ID, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
        if (affixes.contains(REGENERATION)) {
            mob.addEffect(new MobEffectInstance(MobEffects.REGENERATION, -1, 0));
        }
        if (affixes.contains(INVISIBILITY)) {
            mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, -1, 0));
        }
    }

    private static void applyName(Mob mob, int level, List<String> affixes) {
        MutableComponent base = mob.getCustomName() != null
                ? mob.getCustomName().copy()
                : mob.getType().getDescription().copy();
        MutableComponent name = Component.literal("Lv:" + level + " ").append(base);
        if (!affixes.isEmpty()) {
            MutableComponent affixText = Component.empty();
            for (int i = 0; i < affixes.size(); i++) {
                if (i > 0) {
                    affixText.append(", ");
                }
                affixText.append(Component.translatable("affix.craftminecore." + affixes.get(i)));
            }
            name.append(" [").append(affixText).append("]");
        }
        mob.setCustomName(name);
        mob.setCustomNameVisible(true);
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Mob mob) {
            float amount = event.getAmount();
            if (hasAffix(mob, TOUGH)) {
                amount *= 0.5F;
            }
            if (hasAffix(mob, THORNS) && !event.getSource().is(DamageTypes.THORNS)
                    && mob.level() instanceof ServerLevel level) {
                Entity sourceEntity = event.getSource().getEntity();
                if (sourceEntity instanceof LivingEntity attacker && attacker != mob) {
                    attacker.hurtServer(level, level.damageSources().thorns(mob), amount * 0.3F);
                }
            }
            event.setAmount(amount);
        }
        if (event.getSource().getEntity() instanceof Mob attacker && attacker != entity
                && hasAffix(attacker, RAGE)
                && attacker.getHealth() < attacker.getMaxHealth() * 0.5F) {
            event.setAmount(event.getAmount() * 1.5F);
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob.level().isClientSide()) {
            return;
        }
        List<String> affixes = affixesOf(mob);
        if (affixes.contains(REVIVE) && !mob.getPersistentData().getBooleanOr(TAG_REVIVE_USED, false)) {
            mob.getPersistentData().putBoolean(TAG_REVIVE_USED, true);
            event.setCanceled(true);
            mob.deathTime = 0;
            mob.setHealth(Math.max(1.0F, mob.getMaxHealth() * 0.5F));
            if (mob.level() instanceof ServerLevel level) {
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                        SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
            return;
        }
        if (mob.level() instanceof ServerLevel level) {
            if (affixes.contains(EXPLODE)) {
                level.explode(mob, mob.getX(), mob.getY(), mob.getZ(), 2.0F, Level.ExplosionInteraction.MOB);
            }
            if (affixes.contains(DEATH_SUMMON)) {
                BlockPos pos = mob.blockPosition();
                for (int i = 0; i < 2; i++) {
                    EntityType.ZOMBIE.spawn(level, pos, EntitySpawnReason.EVENT);
                }
            }
        }
    }

    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0F) {
            return;
        }
        LivingEntity victim = event.getEntity();
        // 受击瞬移：受击者是带词条的怪物。
        if (victim instanceof Mob victimMob && hasAffix(victimMob, BLINK)
                && victimMob.getRandom().nextFloat() < 0.25F) {
            double dx = victimMob.getX() + (victimMob.getRandom().nextDouble() - 0.5D) * 16.0D;
            double dz = victimMob.getZ() + (victimMob.getRandom().nextDouble() - 0.5D) * 16.0D;
            victimMob.randomTeleport(dx, victimMob.getY(), dz, true);
        }
        if (!(event.getSource().getEntity() instanceof Mob attacker) || attacker == victim) {
            return;
        }
        List<String> affixes = affixesOf(attacker);
        if (affixes.isEmpty()) {
            return;
        }
        if (affixes.contains(SLOWING)) {
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 0), attacker);
        }
        if (affixes.contains(FROST_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), attacker);
        }
        if (affixes.contains(POISON_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), attacker);
        }
        if (affixes.contains(WEAKNESS_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), attacker);
        }
        if (affixes.contains(BLIND_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), attacker);
        }
        if (affixes.contains(WITHER_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0), attacker);
        }
        if (affixes.contains(HUNGER_ATTACK)) {
            victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0), attacker);
        }
        if (affixes.contains(FIRE_ATTACK)) {
            victim.igniteForSeconds(5.0F);
        }
        if (affixes.contains(KNOCKBACK_ATTACK)) {
            victim.knockback(0.5D, attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ());
        }
        if (affixes.contains(LIFESTEAL)) {
            attacker.heal(event.getNewDamage() * 0.25F);
        }
        if (affixes.contains(LIGHTNING) && attacker.getRandom().nextFloat() < 0.2F
                && victim.level() instanceof ServerLevel level) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
            if (bolt != null) {
                bolt.snapTo(victim.getX(), victim.getY(), victim.getZ());
                bolt.setVisualOnly(false);
                level.addFreshEntity(bolt);
            }
        }
    }

    public static void onKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Mob mob && hasAffix(mob, KNOCKBACK_IMMUNE)) {
            event.setStrength(0.0F);
        }
    }
}
