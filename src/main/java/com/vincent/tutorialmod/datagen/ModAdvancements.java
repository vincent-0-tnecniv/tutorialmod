package com.vincent.tutorialmod.datagen;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.block.ModBlocks;
import com.vincent.tutorialmod.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger.TriggerInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public class ModAdvancements extends AdvancementProvider {
    public ModAdvancements(BootstrapContext<Advancement> context) {
        super(List.of(TutorialModAdvancements::new));
    }

    public static class TutorialModAdvancements extends AdvancementSubProvider {
        protected TutorialModAdvancements(BootstrapContext<Advancement> output) {
            super(output);
        }

        @Override
        public void generate() {
            var items = output.lookup(Registries.ITEM);
            var blocks = output.lookup(Registries.BLOCK);

            AdvancementHolder root = Advancement.Builder.advancement()
                    .rootDisplay(
                            ModItems.AZURITE.get(),
                            Component.translatable("advancements.tutorialmod.root.title"),
                            Component.translatable("advancements.tutorialmod.root.description"),
                            Identifier.withDefaultNamespace("gui/advancements/backgrounds/adventure"),
                            AdvancementType.TASK,
                            false,
                            false,
                            false
                    )
                    .addCriterion("has_azurite", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items, ModItems.AZURITE.get())))
                    .save(output, Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, "tutorialmod/root"));

            AdvancementHolder plantSeed = Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            ModItems.RICE_SHOOT.get(),
                            Component.translatable("advancements.tutorialmod.plant_custom.title"),
                            Component.translatable("advancements.tutorialmod.plant_custom.description"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("berries", TriggerInstance.placedBlock(blocks, ModBlocks.GOJI_BERRY_BUSH.get()))
                    .addCriterion("rice", TriggerInstance.placedBlock(blocks, ModBlocks.RICE_CROP.get()))
                    .addCriterion("onion", TriggerInstance.placedBlock(blocks, ModBlocks.ONION_CROP.get()))
                    .save(output, "tutorialmod/plant_custom");

            AdvancementHolder metalDetector = Advancement.Builder.advancement()
                    .parent(plantSeed)
                    .display(
                            ModItems.METAL_DETECTOR.get(),
                            Component.translatable("advancements.tutorialmod.metal_detector.title"),
                            Component.translatable("advancements.tutorialmod.metal_detector.description"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("metal_detector", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(LocationPredicate.Builder.location().setCanSeeSky(true),
                            ItemPredicate.Builder.item().of(items, ModItems.METAL_DETECTOR.asItem())))
                    .save(output, Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, "tutorialmod/metal_detector"));
        }
    }

    // however many nested classes there are here, however many advancement TABS are created
}
