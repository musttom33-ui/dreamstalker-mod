package com.mussy.dreamstalker;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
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
import net.minecraft.client.resources.SkinManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

public class StalkerRenderer extends MobRenderer<StalkerEntity, PlayerModel<StalkerEntity>> {
    private static final ResourceLocation DREAMSTALKER_TEXTURE =
            new ResourceLocation("dreamstalker", "textures/entity/dreamstalker.png");
    private static final String MUSTTOM_USERNAME = "musttom";

    private volatile ResourceLocation musttomSkinTexture;

    public StalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        requestMusttomSkin();
    }

    private void requestMusttomSkin() {
        UUID offlineUuid = UUID.nameUUIDFromBytes(
                ("OfflinePlayer:" + MUSTTOM_USERNAME).getBytes(StandardCharsets.UTF_8));
        GameProfile profile = new GameProfile(offlineUuid, MUSTTOM_USERNAME);

        Minecraft.getInstance().getSkinManager().registerSkins(
                profile,
                (map) -> {
                    MinecraftProfileTexture skin = map.get(SkinManager.SkinType.SKIN);
                    if (skin != null) {
                        ResourceLocation location = Minecraft.getInstance().getSkinManager()
                                .getInsecureSkinLocation(profile, MinecraftProfileTexture.Type.SKIN);
                        if (location != null) {
                            musttomSkinTexture = location;
                        }
                    }
                },
                false
        );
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

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(DREAMSTALKER_TEXTURE));
        CustomMeshLoader.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(StalkerEntity entity) {
        if (entity.isDisguisedAsPlayer() && musttomSkinTexture != null) {
            return musttomSkinTexture;
        }
        return DREAMSTALKER_TEXTURE;
    }
}
