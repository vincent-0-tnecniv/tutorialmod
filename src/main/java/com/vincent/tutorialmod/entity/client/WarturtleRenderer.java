package com.vincent.tutorialmod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.entity.custom.Warturtle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class WarturtleRenderer extends MobRenderer<Warturtle, WarturtleRenderState, WarturtleModel> {
    public WarturtleRenderer(EntityRendererProvider.Context context) {
        super(context, new WarturtleModel(context.bakeLayer(ModModelLayerLocations.WARTURTLE)), 0.8f);
        this.addLayer(new WarturtleArmorRenderLayer(this, context.getModelSet()));
    }

    @Override
    public WarturtleRenderState createRenderState() {
        return new WarturtleRenderState();
    }

    @Override
    public void extractRenderState(Warturtle entity, WarturtleRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.hidingAnimationState.copyFrom(entity.sittingTransitionAnimationState);
        state.sittingAnimationState.copyFrom(entity.sittingAnimationState);
        state.emergeAnimationState.copyFrom(entity.standingTransitionAnimationState);

        state.hasT1Chest = entity.hasT1Chest();
        state.hasT2Chest = entity.hasT2Chest();
        state.hasT3Chest = entity.hasT3Chest();

        state.armorItem = entity.getBodyArmorItem();
        state.dyeColor = entity.getSwag();
    }

    @Override
    public Identifier getTextureLocation(WarturtleRenderState warturtleRenderState) {
        return Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, "textures/entity/warturtle/warturtle.png");
    }

    @Override
    public void submit(WarturtleRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.isBaby) {
            poseStack.scale(0.35f, 0.35f, 0.35f);
        } else {
            poseStack.scale(1, 1, 1);
        }

        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
