package com.example.crimsonstorm.network;

import com.example.crimsonstorm.CrimsonStormMod;
import com.example.crimsonstorm.ability.CrimsonTimeStop;
import com.example.crimsonstorm.item.CrimsonGauntletItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class CrimsonNetworking {

    public record AbilityUsePayload(int abilityId) implements CustomPayload {
        public static final CustomPayload.Id<AbilityUsePayload> ID =
                new CustomPayload.Id<>(Identifier.of(CrimsonStormMod.MOD_ID, "ability_use"));

        public static final PacketCodec<RegistryByteBuf, AbilityUsePayload> CODEC =
                PacketCodec.tuple(PacketCodecs.VAR_INT, AbilityUsePayload::abilityId, AbilityUsePayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record TimeStopSyncPayload(int remainingTicks) implements CustomPayload {
        public static final CustomPayload.Id<TimeStopSyncPayload> ID =
                new CustomPayload.Id<>(Identifier.of(CrimsonStormMod.MOD_ID, "timestop_sync"));

        public static final PacketCodec<RegistryByteBuf, TimeStopSyncPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.VAR_INT, TimeStopSyncPayload::remainingTicks, TimeStopSyncPayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(AbilityUsePayload.ID, AbilityUsePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TimeStopSyncPayload.ID, TimeStopSyncPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(AbilityUsePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                ItemStack main = player.getMainHandStack();
                ItemStack off = player.getOffHandStack();
                if (!(main.getItem() instanceof CrimsonGauntletItem) && !(off.getItem() instanceof CrimsonGauntletItem)) {
                    return;
                }
                switch (payload.abilityId()) {
                    case 1 -> CrimsonGauntletItem.triggerBloodStorm(player);
                    case 2 -> CrimsonGauntletItem.triggerBlitzStep(player);
                    case 3 -> CrimsonGauntletItem.triggerCataclysm(player);
                    case 4 -> CrimsonTimeStop.activate(player);
                }
            });
        });
    }

    public static void broadcastTimeStop(MinecraftServer server, int remainingTicks) {
        TimeStopSyncPayload packet = new TimeStopSyncPayload(remainingTicks);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(p, packet);
        }
    }
}
