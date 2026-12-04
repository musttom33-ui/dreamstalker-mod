package com.mussy.dreamstalker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class StalkerRenderer extends MobRenderer<StalkerEntity, PlayerModel<StalkerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("dreamstalker", "textures/entity/dreamstalker.png");
    private static final String DISGUISE_USERNAME = "musttom";

    public StalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public void render(StalkerEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.isDisguisedAsPlayer()) {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            return;
        }

        poseStack.pushPose();
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        CustomMeshLoader.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(StalkerEntity entity) {
        // Reuse the real client-side skin texture when musttom is present in the world.
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            return minecraft.level.players().stream()
                    .filter(player -> player.getGameProfile().getName().equalsIgnoreCase(DISGUISE_USERNAME))
                    .findFirst()
                    .map(player -> player.getSkinTextureLocation())
                    .orElseGet(() -> DefaultPlayerSkin.getDefaultSkin(entity.getUUID()));
        }
        return DefaultPlayerSkin.getDefaultSkin(entity.getUUID());
    }
}
