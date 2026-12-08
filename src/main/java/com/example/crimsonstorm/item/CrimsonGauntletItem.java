package com.example.crimsonstorm.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class CrimsonGauntletItem extends Item {

    public CrimsonGauntletItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.getWorld().isClient) {
            target.damage(attacker.getDamageSources().magic(), 8.0f);
            target.setOnFireFor(3);
            attacker.getWorld().playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.8f, 1.3f);
        }
        return super.postHit(stack, target, attacker);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            if (user.isSneaking()) {
                triggerJudgmentBolt(serverPlayer);
            } else {
                triggerCrimsonDash(serverPlayer);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    public static void triggerCrimsonDash(ServerPlayerEntity player) {
        Vec3d look = player.getRotationVector().normalize();
        player.setVelocity(look.x * 2.2, Math.max(0.35, look.y * 1.6), look.z * 2.2);
        player.velocityModified = true;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 2, false, false));

        ServerWorld sw = player.getServerWorld();
        Vec3d center = player.getPos().add(look.multiply(3.0));
        double radius = 3.5;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));

        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().playerAttack(player), 12.0f);
            target.takeKnockback(1.2, -look.x, -look.z);
        }

        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_TRIDENT_RIPTIDE_3.value(), SoundCategory.PLAYERS, 1.0f, 0.8f);
    }

    public static void triggerJudgmentBolt(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        HitResult hit = player.raycast(24.0, 0.0f, false);
        Vec3d targetPos = hit.getPos();

        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
        if (bolt != null) {
            bolt.refreshPositionAfterTeleport(targetPos);
            bolt.setCosmetic(true);
            sw.spawnEntity(bolt);
        }

        double radius = 4.5;
        Box box = new Box(targetPos.subtract(radius, radius, radius), targetPos.add(radius, radius, radius));
        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().lightningBolt(), 18.0f);
            target.setOnFireFor(5);
            Vec3d push = target.getPos().subtract(targetPos).normalize();
            target.takeKnockback(2.0, -push.x, -push.z);
        }

        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.2f, 0.7f);
    }

    public static void triggerBloodStorm(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d center = player.getPos();
        double radius = 7.0;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));

        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().lightningBolt(), 16.0f);
            Vec3d push = target.getPos().subtract(center).normalize();
            target.takeKnockback(2.4, -push.x, -push.z);
        }

        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.0f, 0.6f);
        player.sendMessage(Text.literal("§4Кровавый Шторм!"), true);
    }

    public static void triggerBlitzStep(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d start = player.getEyePos();
        Vec3d look = player.getRotationVector().normalize();
        double range = 18.0;

        Box searchBox = player.getBoundingBox().stretch(look.multiply(range)).expand(2.5);
        LivingEntity bestTarget = null;
        double bestDist = range + 1.0;

        for (Entity e : sw.getOtherEntities(player, searchBox)) {
            if (e instanceof LivingEntity living && living.isAlive()) {
                double d = start.distanceTo(living.getPos());
                if (d < bestDist) {
                    bestDist = d;
                    bestTarget = living;
                }
            }
        }

        if (bestTarget != null) {
            Vec3d behind = bestTarget.getPos().subtract(bestTarget.getRotationVector().normalize().multiply(1.8));
            player.requestTeleport(behind.x, behind.y, behind.z);
            bestTarget.damage(player.getDamageSources().playerAttack(player), 20.0f);

            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(bestTarget.getPos());
                bolt.setCosmetic(true);
                sw.spawnEntity(bolt);
            }
        } else {
            Vec3d dest = player.getPos().add(look.multiply(10.0));
            player.requestTeleport(dest.x, dest.y, dest.z);
        }

        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.1f, 0.8f);
        player.sendMessage(Text.literal("§cБагровый Блиц-Шаг!"), true);
    }

    public static void triggerCataclysm(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        HitResult hit = player.raycast(30.0, 0.0f, false);
        Vec3d center = hit.getPos();

        for (int i = 0; i < 5; i++) {
            double angle = (Math.PI * 2.0 / 5.0) * i;
            Vec3d pos = center.add(Math.cos(angle) * 3.0, 0, Math.sin(angle) * 3.0);
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(pos);
                bolt.setCosmetic(true);
                sw.spawnEntity(bolt);
            }
        }

        double radius = 8.0;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().lightningBolt(), 28.0f);
            target.setOnFireFor(6);
            Vec3d push = target.getPos().subtract(center).normalize();
            target.takeKnockback(2.8, -push.x, -push.z);
        }

        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.5f, 0.5f);
        player.sendMessage(Text.literal("§4§lУЛЬТА: БАГРОВЫЙ КАТАКЛИЗМ!"), true);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§4ПКМ: §7Алый Рывок"));
        tooltip.add(Text.literal("§4Shift + ПКМ: §7Молния Суда"));
        tooltip.add(Text.literal("§c[R]: §7Кровавый Шторм"));
        tooltip.add(Text.literal("§c[G]: §7Багровый Блиц-Шаг"));
        tooltip.add(Text.literal("§4[V]: §7Ульта — Багровый Катаклизм"));
        tooltip.add(Text.literal("§4§l[X]: §cОстановка Времени (10 сек)"));
    }
}
