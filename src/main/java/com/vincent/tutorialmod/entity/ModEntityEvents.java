package com.vincent.tutorialmod.entity;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.entity.client.*;
import com.vincent.tutorialmod.entity.custom.Dodo;
import com.vincent.tutorialmod.entity.custom.Warturtle;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = TutorialMod.MOD_ID)
public class ModEntityEvents {

    @SubscribeEvent
    private static void setupRenderers(FMLCommonSetupEvent event) {
        // register renderers here
        EntityRenderers.register(ModEntities.DODO.get(), DodoRenderer::new);
        EntityRenderers.register(ModEntities.WARTURTLE.get(), WarturtleRenderer::new);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        // register attributes here
        event.put(ModEntities.DODO.get(), Dodo.createAttributes().build());
        event.put(ModEntities.WARTURTLE.get(), Warturtle.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event){
        // register layers here
        event.registerLayerDefinition(ModModelLayerLocations.DODO, DodoModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayerLocations.WARTURTLE, WarturtleModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayerLocations.WARTURTLE_ARMOR, WarturtleModel::createBodyLayer);
        // When the two model layers share a same method, what happens is that the armored warturtle actually has two renders on each:
        // 1. The warturtle itself (obviously)
        // 2. The armor of the turtle
        // However, from an optim-POV, this might cause more lag when there are more armored warturtles in the region
    }
}
