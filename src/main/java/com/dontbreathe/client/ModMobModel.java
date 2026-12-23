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

import java.util.ArrayList;
import java.util.List;

public class ModMobModel<T extends LivingEntity> extends EntityModel<T> {
    public static class Props {
        public int extraArmPairs = 0;
        public boolean skullHead = false;
        public int texWidth = 64, texHeight = 64;
        public float legLength = 12, armLength = 12, limbWidth = 4, bodyWidth = 8;
        public float neckLength = 0;
        public boolean hood = false;
        public int extraLegPairs = 0;
        public boolean weapon = false;
        public boolean ovalBody = false;
        public boolean singleEye = false;

        public static Props standard() { return new Props(); }
        public Props arms(int pairs) { this.extraArmPairs = pairs; return this; }
        public Props skull() { this.skullHead = true; return this; }
        public Props legLength(float v) { this.legLength = v; return this; }
        public Props armLength(float v) { this.armLength = v; return this; }
        public Props limbWidth(float v) { this.limbWidth = v; return this; }
        public Props bodyWidth(float v) { this.bodyWidth = v; return this; }
        public Props neck(float v) { this.neckLength = v; return this; }
        public Props hood() { this.hood = true; return this; }
        public Props extraLegs(int pairs) { this.extraLegPairs = pairs; return this; }
        public Props weapon() { this.weapon = true; return this; }
        public Props ovalBody() { this.ovalBody = true; return this; }
        public Props singleEye() { this.singleEye = true; return this; }
    }

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart[] extraArms;
    private final ModelPart[] extraLegs;

    public ModMobModel(ModelPart root, Props p) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.extraArms = new ModelPart[p.extraArmPairs * 2];
        for (int i = 0; i < p.extraArmPairs; i++) {
            this.extraArms[i * 2] = root.getChild("extra_right_arm_" + i);
            this.extraArms[i * 2 + 1] = root.getChild("extra_left_arm_" + i);
        }
        this.extraLegs = new ModelPart[p.extraLegPairs * 2];
        for (int i = 0; i < p.extraLegPairs; i++) {
            this.extraLegs[i * 2] = root.getChild("extra_right_leg_" + i);
            this.extraLegs[i * 2 + 1] = root.getChild("extra_left_leg_" + i);
        }
    }

    public static LayerDefinition createLayer(Props p) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        float headScale = p.skullHead ? 1.5f : 1.0f;
        float halfBody = p.bodyWidth / 2.0f;
        float halfLimb = p.limbWidth / 2.0f;
        float armX = halfBody + 1.0f;
        float legX = p.bodyWidth / 4.0f;
        float baseY = 12.0f - p.legLength;

        if (p.neckLength > 0) {
            root.addOrReplaceChild("neck",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, baseY - p.neckLength, -1.5f, 3.0f, p.neckLength, 3.0f),
                    PartPose.ZERO);
        }

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f * headScale, -8.0f * headScale, -4.0f * headScale,
                        8.0f * headScale, 8.0f * headScale, 8.0f * headScale),
                PartPose.offset(0.0f, baseY - p.neckLength, 0.0f));
        if (p.skullHead) {
            head.addOrReplaceChild("face",
                    CubeListBuilder.create().texOffs(0, 24).addBox(-3.0f, -6.0f, -4.5f, 6.0f, 3.0f, 1.0f),
                    PartPose.ZERO);
            // Skull jaw and dark eye sockets
            head.addOrReplaceChild("jaw",
                    CubeListBuilder.create().texOffs(0, 24).addBox(-3.0f, -1.0f, -4.0f, 6.0f, 2.0f, 4.0f),
                    PartPose.ZERO);
            head.addOrReplaceChild("socket_left",
                    CubeListBuilder.create().texOffs(0, 24).addBox(-3.0f, -6.0f, -4.6f, 2.0f, 2.0f, 0.5f),
                    PartPose.ZERO);
            head.addOrReplaceChild("socket_right",
                    CubeListBuilder.create().texOffs(0, 24).addBox(1.0f, -6.0f, -4.6f, 2.0f, 2.0f, 0.5f),
                    PartPose.ZERO);
        }
        if (p.singleEye) {
            head.addOrReplaceChild("eye",
                    CubeListBuilder.create().texOffs(0, 24).addBox(-2.0f, -6.0f, -4.6f, 4.0f, 4.0f, 0.5f),
                    PartPose.ZERO);
        }
        if (p.hood) {
            head.addOrReplaceChild("hood_base",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -10.0f, -4.5f, 9.0f, 4.0f, 9.0f),
                    PartPose.ZERO);
            head.addOrReplaceChild("hood_mid",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -14.0f, -3.0f, 6.0f, 4.0f, 6.0f),
                    PartPose.ZERO);
            head.addOrReplaceChild("hood_tip",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -17.0f, -1.5f, 3.0f, 3.0f, 3.0f),
                    PartPose.ZERO);
        }

        if (p.ovalBody) {
            root.addOrReplaceChild("body",
                    CubeListBuilder.create()
                            .texOffs(16, 16).addBox(-halfBody + 1.0f, 0.0f, -2.0f, p.bodyWidth - 2.0f, 4.0f, 4.0f)
                            .texOffs(16, 16).addBox(-halfBody, 4.0f, -2.5f, p.bodyWidth, 5.0f, 5.0f)
                            .texOffs(16, 16).addBox(-halfBody + 1.0f, 9.0f, -2.0f, p.bodyWidth - 2.0f, 3.0f, 4.0f),
                    PartPose.offset(0.0f, baseY, 0.0f));
        } else {
            root.addOrReplaceChild("body",
                    CubeListBuilder.create().texOffs(16, 16).addBox(-halfBody, 0.0f, -2.0f, p.bodyWidth, 12.0f, 4.0f),
                    PartPose.offset(0.0f, baseY, 0.0f));
        }

        List<PartDefinition> arms = new ArrayList<>();
        arms.add(root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16).addBox(-p.limbWidth, -2.0f, -halfLimb,
                        p.limbWidth, p.armLength, p.limbWidth),
                PartPose.offset(-armX, baseY + 2.0f, 0.0f)));
        arms.add(root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0.0f, -2.0f, -halfLimb,
                        p.limbWidth, p.armLength, p.limbWidth),
                PartPose.offset(armX, baseY + 2.0f, 0.0f)));

        for (int i = 0; i < p.extraArmPairs; i++) {
            float y = baseY + 4.0f + i * 4.0f;
            arms.add(root.addOrReplaceChild("extra_right_arm_" + i,
                    CubeListBuilder.create().texOffs(40, 16).addBox(-p.limbWidth, -2.0f, -halfLimb,
                            p.limbWidth, p.armLength, p.limbWidth),
                    PartPose.offset(-armX, y, 0.0f)));
            arms.add(root.addOrReplaceChild("extra_left_arm_" + i,
                    CubeListBuilder.create().texOffs(40, 16).mirror().addBox(0.0f, -2.0f, -halfLimb,
                            p.limbWidth, p.armLength, p.limbWidth),
                    PartPose.offset(armX, y, 0.0f)));
        }

        if (p.skullHead) {
            for (PartDefinition arm : arms) {
                arm.addOrReplaceChild("spike",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, p.armLength - 2.0f, -0.5f, 1.0f, 10.0f, 1.0f),
                        PartPose.ZERO);
            }
        }
        if (p.weapon) {
            arms.get(0).addOrReplaceChild("rifle",
                    CubeListBuilder.create().texOffs(40, 16).addBox(-1.0f, p.armLength - 4.0f, -8.0f, 2.0f, 2.0f, 12.0f),
                    PartPose.ZERO);
        }

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16).addBox(-halfLimb, 0.0f, -halfLimb,
                        p.limbWidth, p.legLength, p.limbWidth),
                PartPose.offset(-legX, baseY + 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-halfLimb, 0.0f, -halfLimb,
                        p.limbWidth, p.legLength, p.limbWidth),
                PartPose.offset(legX, baseY + 12.0f, 0.0f));

        for (int i = 0; i < p.extraLegPairs; i++) {
            float offset = legX + 2.0f * (i + 1);
            root.addOrReplaceChild("extra_right_leg_" + i,
                    CubeListBuilder.create().texOffs(0, 16).addBox(-halfLimb, 0.0f, -halfLimb,
                            p.limbWidth, p.legLength, p.limbWidth),
                    PartPose.offset(-offset, baseY + 12.0f, 0.0f));
            root.addOrReplaceChild("extra_left_leg_" + i,
                    CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-halfLimb, 0.0f, -halfLimb,
                            p.limbWidth, p.legLength, p.limbWidth),
                    PartPose.offset(offset, baseY + 12.0f, 0.0f));
        }

        return LayerDefinition.create(mesh, p.texWidth, p.texHeight);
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
        for (int i = 0; i < this.extraLegs.length; i++) {
            this.extraLegs[i].xRot = (i % 2 == 0 ? this.rightLeg : this.leftLeg).xRot;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
