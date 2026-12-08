package com.example.crimsonstorm.ability;

import com.example.crimsonstorm.network.CrimsonNetworking;
import com.example.crimsonstorm.sound.CrimsonSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.tick.TickManager;

import java.util.UUID;

public class CrimsonTimeStop {
    public static final int DURATION_TICKS = 200; // 10 seconds
    private static int remainingTicks = 0;
    private static UUID casterUuid = null;

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(CrimsonTimeStop::onServerTick);
    }

    public static void activate(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        remainingTicks = DURATION_TICKS;
        casterUuid = player.getUuid();

        TickManager tickManager = server.getTickManager();
        tickManager.setFrozen(true);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, DURATION_TICKS, 1, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, DURATION_TICKS, 1, false, false));

        if (player.getWorld() instanceof ServerWorld sw) {
            CrimsonVfx.playTimeStopVfx(sw, player.getPos());
        }

        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                CrimsonSounds.SANDEVISTAN_PULSE,
                SoundCategory.PLAYERS,
                1.4f,
                0.95f
        );

        player.sendMessage(Text.literal("§4§lБАГРОВАЯ ОСТАНОВКА ВРЕМЕНИ §c(10 сек)"), true);
        CrimsonNetworking.broadcastTimeStop(server, remainingTicks);
    }

    private static void onServerTick(MinecraftServer server) {
        if (remainingTicks <= 0) return;

        remainingTicks--;
        TickManager tickManager = server.getTickManager();

        if (remainingTicks == 0) {
            tickManager.setFrozen(false);
            casterUuid = null;
            CrimsonNetworking.broadcastTimeStop(server, 0);

            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                p.getWorld().playSound(
                        null,
                        p.getBlockPos(),
                        SoundEvents.BLOCK_BEACON_DEACTIVATE,
                        SoundCategory.PLAYERS,
                        1.0f,
                        0.7f
                );
            }
        } else {
            if (!tickManager.isFrozen()) {
                tickManager.setFrozen(true);
            }
            if (casterUuid != null) {
                ServerPlayerEntity caster = server.getPlayerManager().getPlayer(casterUuid);
                if (caster != null && caster.getWorld() instanceof ServerWorld sw) {
                    Box area = caster.getBoundingBox().expand(48.0);
                    for (Entity e : sw.getOtherEntities(caster, area)) {
                        if (e instanceof LivingEntity && !(e instanceof ServerPlayerEntity)) {
                            e.setVelocity(0, 0, 0);
                            e.velocityModified = true;
                        }
                    }
                }
            }
        }
    }

    public static boolean isTimeStopped() {
        return remainingTicks > 0;
    }

    public static UUID getCasterUuid() {
        return casterUuid;
    }
}
