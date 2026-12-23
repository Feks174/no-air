package com.dontbreathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class ModMobModel<T extends LivingEntity> extends EntityModel<T> {
    public record Props(int extraArmPairs, boolean skullHead, int texWidth, int texHeight,
                        float legLength, float armLength, float limbWidth, float bodyWidth) {
        public static Props standard() {
            return new Props(0, false, 64, 64, 12, 12, 4, 8);
        }
    }

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart[] extraArms;

    public ModMobModel(ModelPart root, int extraArmPairs) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.extraArms = new ModelPart[extraArmPairs * 2];
        for (int i = 0; i < extraArmPairs; i++) {
            this.extraArms[i * 2] = root.getChild("extra_right_arm_" + i);
            this.extraArms[i * 2 + 1] = root.getChild("extra_left_arm_" + i);
        }
    }

    public static LayerDefinition createLayer(Props p) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        float headScale = p.skullHead() ? 1.5f : 1.0f;
        float halfBody = p.bodyWidth() / 2.0f;
        float halfLimb = p.limbWidth() / 2.0f;
        float armX = halfBody + 1.0f;
        float legX = p.bodyWidth() / 4.0f;

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f * headScale, -8.0f * headScale, -4.0f * headScale,
                        8.0f * headScale, 8.0f * headScale, 8.0f * headScale),
                PartPose.ZERO);
        if (p.skullHead()) {
            head.addOrReplaceChild("face",
                    CubeListBuilder.create().texOffs(0, 24).addBox(-3.0f, -6.0f, -4.5f, 6.0f, 3.0f, 1.0f),
                    PartPose.ZERO);
        }

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-halfBody, 0.0f, -2.0f, p.bodyWidth(), 12.0f, 4.0f),
                PartPose.ZERO);
        java.util.List<PartDefinition> arms = new java.util.ArrayList<>();
        arms.add(root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(-p.limbWidth(), -2.0f, -halfLimb,
                        p.limbWidth(), p.armLength(), p.limbWidth()),
                PartPose.offset(-armX, 2.0f, 0.0f)));
        arms.add(root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0.0f, -2.0f, -halfLimb,
                        p.limbWidth(), p.armLength(), p.limbWidth()),
                PartPose.offset(armX, 2.0f, 0.0f)));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-halfLimb, 0.0f, -halfLimb,
                        p.limbWidth(), p.legLength(), p.limbWidth()),
                PartPose.offset(-legX, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-halfLimb, 0.0f, -halfLimb,
                        p.limbWidth(), p.legLength(), p.limbWidth()),
                PartPose.offset(legX, 12.0f, 0.0f));

        for (int i = 0; i < p.extraArmPairs(); i++) {
            float y = 4.0f + i * 4.0f;
            arms.add(root.addOrReplaceChild("extra_right_arm_" + i,
                    CubeListBuilder.create().texOffs(40, 16).addBox(-p.limbWidth(), -2.0f, -halfLimb,
                            p.limbWidth(), p.armLength(), p.limbWidth()),
                    PartPose.offset(-armX, y, 0.0f)));
            arms.add(root.addOrReplaceChild("extra_left_arm_" + i,
                    CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0.0f, -2.0f, -halfLimb,
                            p.limbWidth(), p.armLength(), p.limbWidth()),
                    PartPose.offset(armX, y, 0.0f)));
        }

        if (p.skullHead()) {
            // Long spear-like spikes extending from every arm
            for (PartDefinition arm : arms) {
                arm.addOrReplaceChild("spike",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, p.armLength() - 2.0f, -0.5f, 1.0f, 10.0f, 1.0f),
                        PartPose.ZERO);
            }
        }

        return LayerDefinition.create(mesh, p.texWidth(), p.texHeight());
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0f);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0f);
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        for (ModelPart arm : this.extraArms) {
            arm.xRot = this.rightArm.xRot * 0.5f;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
