package com.example.crimsonstorm.client;

import com.example.crimsonstorm.CrimsonStormClient;
import com.example.crimsonstorm.CrimsonStormMod;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;

public class GauntletHandRenderer {
    private static final ItemStack GAUNTLET_STACK = new ItemStack(CrimsonStormMod.CRIMSON_GAUNTLET);

    public static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityType.PLAYER && entityRenderer.getModel() instanceof PlayerEntityModel<?>) {
                @SuppressWarnings("unchecked")
                FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> playerCtx =
                        (FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>>) entityRenderer;

                registrationHelper.register(new FeatureRenderer<>(playerCtx) {
                    @Override
                    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
                        if (!CrimsonStormClient.isPlayerEquipped(player.getUuid())) {
                            return;
                        }

                        // Aligned vertically along the arm bone so the compression sleeve wraps cleanly from shoulder to wrist
                        matrices.push();
                        this.getContextModel().setArmAngle(Arm.RIGHT, matrices);
                        matrices.translate(-0.031f, -0.06f, 0.0f);
                        matrices.scale(0.96f, 1.0f, 0.96f);

                        MinecraftClient.getInstance().getItemRenderer().renderItem(
                                player,
                                GAUNTLET_STACK,
                                ModelTransformationMode.THIRD_PERSON_RIGHT_HAND,
                                false,
                                matrices,
                                vertexConsumers,
                                player.getWorld(),
                                light,
                                OverlayTexture.DEFAULT_UV,
                                player.getId()
                        );
                        matrices.pop();
                    }
                });
            }
        });
    }
}
