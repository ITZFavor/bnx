package com.parallax.client;

import com.parallax.ParallaxMod;
import com.parallax.entity.VoidFigureEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EndermanEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Enderman silhouette, stretched, solid black texture, no eyes, no shadow. */
public class VoidFigureRenderer extends MobEntityRenderer<VoidFigureEntity, EndermanEntityModel<VoidFigureEntity>> {
    private static final Identifier TEXTURE = ParallaxMod.id("textures/entity/void_figure.png");

    public VoidFigureRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new EndermanEntityModel<>(ctx.getPart(EntityModelLayers.ENDERMAN)), 0.0f);
    }

    @Override
    protected void scale(VoidFigureEntity entity, MatrixStack matrices, float tickDelta) {
        matrices.scale(1.15f, 1.15f, 1.15f);
    }

    @Override
    public Identifier getTexture(VoidFigureEntity entity) {
        return TEXTURE;
    }
}
