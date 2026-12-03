package com.mussy.dreamstalker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class StalkerModel<T extends StalkerEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HorrorMod.MODID, "stalker"), "main");

    private final ModelPart torso;
    private final ModelPart[] neckSegments = new ModelPart[7];
    private final ModelPart head;

    // 4 Horse legs
    private final ModelPart horseFrontLeft;
    private final ModelPart horseFrontRight;
    private final ModelPart horseBackLeft;
    private final ModelPart horseBackRight;

    // 6 Multi-jointed spider legs
    private final ModelPart[] spiderLeft = new ModelPart[3];
    private final ModelPart[] spiderRight = new ModelPart[3];

    // 2 Front clawed arms
    private final ModelPart clawArmLeft;
    private final ModelPart clawArmRight;

    public StalkerModel(ModelPart root) {
        this.torso = root.getChild("torso");

        ModelPart currentParent = this.torso;
        for (int i = 0; i < 7; i++) {
            this.neckSegments[i] = currentParent.getChild("neck_" + i);
            currentParent = this.neckSegments[i];
        }
        this.head = currentParent.getChild("head");

        this.horseFrontLeft = root.getChild("horse_front_left");
        this.horseFrontRight = root.getChild("horse_front_right");
        this.horseBackLeft = root.getChild("horse_back_left");
        this.horseBackRight = root.getChild("horse_back_right");

        for (int i = 0; i < 3; i++) {
            this.spiderLeft[i] = this.torso.getChild("spider_left_" + i);
            this.spiderRight[i] = this.torso.getChild("spider_right_" + i);
        }

        this.clawArmLeft = this.torso.getChild("claw_arm_left");
        this.clawArmRight = this.torso.getChild("claw_arm_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Gaunt emaciated horse torso
        PartDefinition torso = partdefinition.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -5.0F, -12.0F, 9.0F, 9.0F, 24.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 34).addBox(-3.5F, -6.2F, -10.0F, 7.0F, 2.0F, 20.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 9.0F, 0.0F));

        // 7-Segment extendable curved neck
        PartDefinition parent = torso;
        for (int i = 0; i < 7; i++) {
            float yOffset = (i == 0) ? -3.0F : -4.5F;
            float zOffset = (i == 0) ? -11.0F : -1.2F;
            parent = parent.addOrReplaceChild("neck_" + i,
                    CubeListBuilder.create()
                            .texOffs(66, i * 8).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                    PartPose.offset(0.0F, yOffset, zOffset));
        }

        // Gaunt horse head with ears and hollow eye sockets
        PartDefinition head = parent.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 58).addBox(-3.0F, -5.0F, -7.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(30, 58).addBox(-2.0F, -3.5F, -13.0F, 4.0F, 4.5F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(52, 58).addBox(-2.8F, -8.5F, -2.0F, 1.5F, 3.5F, 1.5F, new CubeDeformation(0.0F))
                        .texOffs(58, 58).addBox(1.3F, -8.5F, -2.0F, 1.5F, 3.5F, 1.5F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.5F, 0.0F));

        // 4 Thin horse legs
        partdefinition.addOrReplaceChild("horse_front_left",
                CubeListBuilder.create().texOffs(84, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(3.2F, 9.0F, -9.5F));
        partdefinition.addOrReplaceChild("horse_front_right",
                CubeListBuilder.create().texOffs(96, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-3.2F, 9.0F, -9.5F));
        partdefinition.addOrReplaceChild("horse_back_left",
                CubeListBuilder.create().texOffs(84, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(3.2F, 9.0F, 9.5F));
        partdefinition.addOrReplaceChild("horse_back_right",
                CubeListBuilder.create().texOffs(96, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-3.2F, 9.0F, 9.5F));

        // 6 Multi-jointed spider legs sprouting from sides of torso
        for (int i = 0; i < 3; i++) {
            float zPos = -5.0F + (i * 5.5F);
            PartDefinition leftLeg = torso.addOrReplaceChild("spider_left_" + i,
                    CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                    PartPose.offsetAndRotation(4.5F, 0.0F, zPos, 0.0F, 0.0F, -0.45F));
            leftLeg.addOrReplaceChild("spider_left_tip_" + i,
                    CubeListBuilder.create().texOffs(0, 82).addBox(0.0F, -1.0F, -1.0F, 14.0F, 1.8F, 1.8F),
                    PartPose.offsetAndRotation(11.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.15F));

            PartDefinition rightLeg = torso.addOrReplaceChild("spider_right_" + i,
                    CubeListBuilder.create().texOffs(34, 76).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                    PartPose.offsetAndRotation(-4.5F, 0.0F, zPos, 0.0F, 0.0F, 0.45F));
            rightLeg.addOrReplaceChild("spider_right_tip_" + i,
                    CubeListBuilder.create().texOffs(34, 82).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 1.8F, 1.8F),
                    PartPose.offsetAndRotation(-11.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.15F));
        }

        // 2 Long clawed arms near front chest/shoulders
        PartDefinition leftArm = torso.addOrReplaceChild("claw_arm_left",
                CubeListBuilder.create().texOffs(68, 76).addBox(-1.0F, 0.0F, -1.0F, 2.5F, 13.0F, 2.5F),
                PartPose.offsetAndRotation(4.8F, 2.0F, -10.5F, -0.35F, 0.0F, -0.15F));
        leftArm.addOrReplaceChild("claw_hand_left",
                CubeListBuilder.create()
                        .texOffs(80, 76).addBox(-1.2F, 0.0F, -3.5F, 2.4F, 4.0F, 4.0F)
                        .texOffs(94, 76).addBox(-1.0F, 3.5F, -4.5F, 0.6F, 3.5F, 0.8F)
                        .texOffs(98, 76).addBox(0.4F, 3.5F, -4.5F, 0.6F, 3.5F, 0.8F),
                PartPose.offset(0.0F, 12.5F, 0.0F));

        PartDefinition rightArm = torso.addOrReplaceChild("claw_arm_right",
                CubeListBuilder.create().texOffs(68, 94).addBox(-1.5F, 0.0F, -1.0F, 2.5F, 13.0F, 2.5F),
                PartPose.offsetAndRotation(-4.8F, 2.0F, -10.5F, -0.35F, 0.0F, 0.15F));
        rightArm.addOrReplaceChild("claw_hand_right",
                CubeListBuilder.create()
                        .texOffs(80, 94).addBox(-1.2F, 0.0F, -3.5F, 2.4F, 4.0F, 4.0F)
                        .texOffs(94, 94).addBox(-1.0F, 3.5F, -4.5F, 0.6F, 3.5F, 0.8F)
                        .texOffs(98, 94).addBox(0.4F, 3.5F, -4.5F, 0.6F, 3.5F, 0.8F),
                PartPose.offset(0.0F, 12.5F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float neckExt = entity.getNeckExtension();
        float sway = Mth.sin(ageInTicks * 0.08F) * 0.06F;

        // Multi-segmented neck curve and dynamic extension around corners
        for (int i = 0; i < neckSegments.length; i++) {
            float basePitch = 0.12F + (neckExt * 0.16F);
            neckSegments[i].xRot = basePitch + Mth.cos(ageInTicks * 0.1F + i * 0.5F) * 0.03F;
            neckSegments[i].zRot = sway * (i % 2 == 0 ? 1.0F : -0.6F);
            neckSegments[i].y = ((i == 0) ? -3.0F : -4.5F) - (neckExt * 1.4F);
            neckSegments[i].z = ((i == 0) ? -11.0F : -1.2F) - (neckExt * 1.6F);
        }

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.65F;
        this.head.xRot = (headPitch * ((float) Math.PI / 180F) * 0.5F) - (neckExt * 0.85F);

        // 4 Horse legs walk cycle
        this.horseFrontLeft.xRot = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.horseBackRight.xRot = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.horseFrontRight.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.1F * limbSwingAmount;
        this.horseBackLeft.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.1F * limbSwingAmount;

        // 6 Spider legs coordinated scuttle
        for (int i = 0; i < 3; i++) {
            float phase = i * 1.1F;
            this.spiderLeft[i].yRot = Mth.sin(limbSwing * 1.2F + phase) * 0.45F * limbSwingAmount;
            this.spiderLeft[i].zRot = -0.45F + Math.abs(Mth.cos(limbSwing * 1.2F + phase)) * 0.35F * limbSwingAmount;

            this.spiderRight[i].yRot = -Mth.sin(limbSwing * 1.2F + phase) * 0.45F * limbSwingAmount;
            this.spiderRight[i].zRot = 0.45F - Math.abs(Mth.cos(limbSwing * 1.2F + phase)) * 0.35F * limbSwingAmount;
        }

        // 2 Front clawed arms sway & forward attack slash
        float attackSlash = Mth.sin(this.attackTime * (float) Math.PI) * 1.6F;
        this.clawArmLeft.xRot = -0.35F - attackSlash + Mth.cos(ageInTicks * 0.09F) * 0.08F;
        this.clawArmRight.xRot = -0.35F - attackSlash - Mth.cos(ageInTicks * 0.09F) * 0.08F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        torso.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        horseFrontLeft.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        horseFrontRight.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        horseBackLeft.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        horseBackRight.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
