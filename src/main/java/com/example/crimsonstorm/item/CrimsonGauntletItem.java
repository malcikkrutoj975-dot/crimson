package com.example.crimsonstorm.item;

import com.example.crimsonstorm.ability.CrimsonVfx;
import com.example.crimsonstorm.data.GauntletStateManager;
import com.example.crimsonstorm.sound.CrimsonSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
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
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            GauntletStateManager.equipFromHand(serverPlayer, stack);
            serverPlayer.playSoundToPlayer(CrimsonSounds.SANDEVISTAN_PULSE, SoundCategory.PLAYERS, 0.9f, 1.0f);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    public static void triggerCrimsonDash(ServerPlayerEntity player) {
        Vec3d startPos = player.getPos();
        Vec3d look = player.getRotationVector().normalize();
        player.setVelocity(look.x * 2.2, Math.max(0.35, look.y * 1.6), look.z * 2.2);
        player.velocityModified = true;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 2, false, false));

        ServerWorld sw = player.getServerWorld();
        CrimsonVfx.playDashVfx(sw, startPos, look);

        Vec3d center = player.getPos().add(look.multiply(3.0));
        double radius = 3.5;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));

        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().playerAttack(player), 12.0f);
            target.takeKnockback(1.2, -look.x, -look.z);
            sw.spawnParticles(CrimsonVfx.ANIME_CRIMSON, target.getX(), target.getY() + 1.0, target.getZ(), 18, 0.35, 0.5, 0.35, 0.06);
            sw.spawnParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }

        sw.playSound(null, player.getBlockPos(), CrimsonSounds.CYBER_SLASH, SoundCategory.PLAYERS, 1.15f, 1.0f);
        player.sendMessage(Text.literal("§4Алый Рывок!"), true);
    }

    public static void triggerBloodStorm(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d center = player.getPos();
        CrimsonVfx.playBloodStormVfx(sw, center);

        double radius = 7.0;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));

        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().magic(), 16.0f);
            Vec3d push = target.getPos().subtract(center).normalize();
            target.takeKnockback(2.4, -push.x, -push.z);
            sw.spawnParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }

        sw.playSound(null, player.getBlockPos(), CrimsonSounds.CRIMSON_IMPACT, SoundCategory.PLAYERS, 1.25f, 0.9f);
        player.sendMessage(Text.literal("§4Кровавый Шторм!"), true);
    }

    public static void triggerBlitzStep(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d fromPos = player.getPos();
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

        Vec3d finalPos;
        Vec3d slashDir = new Vec3d(look.x, 0, look.z);
        if (bestTarget != null) {
            Vec3d targetLook = bestTarget.getRotationVector().normalize();
            Vec3d behind = bestTarget.getPos().subtract(targetLook.multiply(1.8));
            player.requestTeleport(behind.x, behind.y, behind.z);
            finalPos = behind;
            slashDir = bestTarget.getPos().subtract(behind);
            if (slashDir.lengthSquared() < 1e-4) {
                slashDir = look;
            }
            bestTarget.damage(player.getDamageSources().playerAttack(player), 20.0f);
            sw.spawnParticles(CrimsonVfx.ANIME_CRIMSON, bestTarget.getX(), bestTarget.getY() + 1.1, bestTarget.getZ(), 24, 0.4, 0.6, 0.4, 0.06);
        } else {
            Vec3d dest = player.getPos().add(look.multiply(10.0));
            player.requestTeleport(dest.x, dest.y, dest.z);
            finalPos = dest;
        }

        CrimsonVfx.playBlitzStepVfx(sw, fromPos, finalPos, slashDir);
        sw.playSound(null, player.getBlockPos(), CrimsonSounds.CYBER_SLASH, SoundCategory.PLAYERS, 1.2f, 1.1f);
        player.sendMessage(Text.literal("§cБагровый Блиц-Шаг!"), true);
    }

    public static void triggerCataclysm(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        HitResult hit = player.raycast(30.0, 0.0f, false);
        Vec3d center = hit.getPos();

        CrimsonVfx.playCataclysmVfx(sw, center);

        double radius = 8.0;
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
            target.damage(player.getDamageSources().magic(), 28.0f);
            target.setOnFireFor(6);
            Vec3d push = target.getPos().subtract(center).normalize();
            target.takeKnockback(2.8, -push.x, -push.z);
            sw.spawnParticles(CrimsonVfx.ANIME_CRIMSON, target.getX(), target.getY() + 1.0, target.getZ(), 20, 0.4, 0.6, 0.4, 0.07);
        }

        sw.playSound(null, player.getBlockPos(), CrimsonSounds.CRIMSON_IMPACT, SoundCategory.PLAYERS, 1.5f, 0.75f);
        player.sendMessage(Text.literal("§4§lУЛЬТА: БАГРОВЫЙ КАТАКЛИЗМ!"), true);
    }

    // New Skill #5: Cyber Overdrive / Redline (Z)
    public static void triggerRedlineSurge(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d center = player.getPos();
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 140, 2, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 140, 1, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 140, 1, false, false));

        CrimsonVfx.playRedlineSurgeVfx(sw, center);
        sw.playSound(null, player.getBlockPos(), CrimsonSounds.REDLINE_SURGE, SoundCategory.PLAYERS, 1.3f, 1.0f);
        player.sendMessage(Text.literal("§c§lКИБЕР-РАЗГОН: КРАСНАЯ ЛИНИЯ!"), true);
    }

    // New Skill #6: Crimson Pulse Slash (B)
    public static void triggerPulseSlash(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        Vec3d start = player.getPos();
        Vec3d look = player.getRotationVector().normalize();
        CrimsonVfx.playPulseSlashVfx(sw, start, look);

        for (int step = 1; step <= 5; step++) {
            Vec3d pt = start.add(new Vec3d(look.x, 0, look.z).normalize().multiply(step * 2.4)).add(0, 1.0, 0);
            double r = 2.6;
            Box box = new Box(pt.subtract(r, r, r), pt.add(r, r, r));
            for (LivingEntity target : sw.getEntitiesByClass(LivingEntity.class, box, e -> e != player)) {
                target.damage(player.getDamageSources().playerAttack(player), 18.0f);
                target.takeKnockback(1.6, -look.x, -look.z);
                sw.spawnParticles(CrimsonVfx.CYBER_NEON_RED, target.getX(), target.getY() + 1.0, target.getZ(), 16, 0.3, 0.5, 0.3, 0.06);
            }
        }

        sw.playSound(null, player.getBlockPos(), CrimsonSounds.CYBER_SLASH, SoundCategory.PLAYERS, 1.35f, 0.9f);
        player.sendMessage(Text.literal("§4Багровый Импульс-Разрез!"), true);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§4ПКМ: §7Надеть рукавник на руку вертикально"));
        tooltip.add(Text.literal("§c[C]: §7Открыть интерфейс рукавника / снять"));
        tooltip.add(Text.literal("§c[R]: §7Кровавый Шторм"));
        tooltip.add(Text.literal("§c[G]: §7Багровый Блиц-Шаг"));
        tooltip.add(Text.literal("§c[Z]: §7Кибер-Разгон: Красная Линия"));
        tooltip.add(Text.literal("§c[B]: §7Багровый Импульс-Разрез"));
        tooltip.add(Text.literal("§4[V]: §7Ульта — Багровый Катаклизм"));
        tooltip.add(Text.literal("§4§l[X]: §cОстановка Времени (10 сек)"));
    }
}
