package com.dontbreathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.Set;

public class BlockbenchEntityModel<T extends LivingEntity> extends EntityModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public BlockbenchEntityModel(BlockbenchModelLoader.LoadedModel loaded) {
        this.root = loaded.layer().bakeRoot();
        Set<String> bones = loaded.bones();
        this.head = bones.contains("head") ? root.getChild("head") : null;
        this.rightArm = bones.contains("right_arm") ? root.getChild("right_arm") : null;
        this.leftArm = bones.contains("left_arm") ? root.getChild("left_arm") : null;
        this.rightLeg = bones.contains("right_leg") ? root.getChild("right_leg") : null;
        this.leftLeg = bones.contains("left_leg") ? root.getChild("left_leg") : null;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (this.head != null) {
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0f);
            this.head.xRot = headPitch * ((float) Math.PI / 180.0f);
        }
        if (this.rightLeg != null) {
            this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        }
        if (this.leftLeg != null) {
            this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        }
        if (this.rightArm != null) {
            this.rightArm.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount;
        }
        if (this.leftArm != null) {
            this.leftArm.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
