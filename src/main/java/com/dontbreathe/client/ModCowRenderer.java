package com.dontbreathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Monster;

public class ModCowRenderer<T extends Monster> extends LivingEntityRenderer<T, CowModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public ModCowRenderer(EntityRendererProvider.Context context, ResourceLocation texture, float scale) {
        super(context, new CowModel<>(CowModel.createBodyLayer().bakeRoot()), 0.5f);
        this.texture = texture;
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(this.scale, this.scale, this.scale);
    }
}
