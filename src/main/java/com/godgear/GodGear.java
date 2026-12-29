package com.godgear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class GodGear implements ModInitializer {
    public static boolean isGod(ItemStack stack, String kind) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getStringOr("godgear", "").equals(kind);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(TogglePayload.TYPE, TogglePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE,
                (payload, context) -> toggle(context.player()));
        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (entity, source, base, taken, blocked) -> { if (!blocked) strike(entity, source); });
        ServerLivingEntityEvents.AFTER_DEATH.register(GodGear::strike);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                armorEffect(player, EquipmentSlot.FEET, "boots", MobEffects.SPEED, 0);
                armorEffect(player, EquipmentSlot.LEGS, "leggings", MobEffects.FIRE_RESISTANCE, 0);
                armorEffect(player, EquipmentSlot.HEAD, "helmet", MobEffects.STRENGTH, 1);
            }
        });
    }

    /** Infinite effect while the piece is worn, removed when it comes off. */
    private static void armorEffect(ServerPlayer player, EquipmentSlot slot, String kind,
                                    Holder<MobEffect> effect, int amplifier) {
        MobEffectInstance current = player.getEffect(effect);
        if (isGod(player.getItemBySlot(slot), kind)) {
            if (current == null || !current.isInfiniteDuration()) {
                player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION,
                        amplifier, true, false, true));
            }
        } else if (current != null && current.isInfiniteDuration() && current.isAmbient()
                && current.getAmplifier() == amplifier) {
            player.removeEffect(effect);
        }
    }

    /** Lightning when a thrown god trident or a riptide spin connects. */
    private static void strike(LivingEntity target, DamageSource source) {
        boolean thrown = source.getDirectEntity() instanceof ThrownTrident t
                && isGod(t.getWeaponItem(), "trident");
        boolean spin = source.getDirectEntity() instanceof ServerPlayer p
                && p.isAutoSpinAttack() && isGod(p.getMainHandItem(), "trident");
        if ((thrown || spin) && target.level() instanceof ServerLevel level) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (bolt == null) return;
            bolt.snapTo(target.getX(), target.getY(), target.getZ());
            bolt.setVisualOnly(true); // no extra damage, fire or burnt loot
            level.addFreshEntity(bolt);
        }
    }

    private static void toggle(ServerPlayer player) {
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!isGod(stack, "trident")) return;
        var registry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var loyalty = registry.getOrThrow(Enchantments.LOYALTY);
        var riptide = registry.getOrThrow(Enchantments.RIPTIDE);
        ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(stack.getEnchantments());
        boolean toRiptide = stack.getEnchantments().getLevel(riptide) == 0;
        enchants.set(loyalty, toRiptide ? 0 : 3);
        enchants.set(riptide, toRiptide ? 4 : 0);
        EnchantmentHelper.setEnchantments(stack, enchants.toImmutable());
        player.displayClientMessage(Component.literal(toRiptide ? "Riptide IV" : "Loyalty III"), true);
    }
}
