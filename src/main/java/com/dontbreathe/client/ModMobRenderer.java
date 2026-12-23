package com.dontbreathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Monster;

public class ModMobRenderer<T extends Monster> extends LivingEntityRenderer<T, ModMobModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public ModMobRenderer(EntityRendererProvider.Context context, int extraArmPairs, boolean skullHead,
                          ResourceLocation texture, int texWidth, int texHeight, float scale) {
        super(context, new ModMobModel<>(ModMobModel.createLayer(extraArmPairs, skullHead, texWidth, texHeight).bakeRoot(), extraArmPairs), 0.5f);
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
