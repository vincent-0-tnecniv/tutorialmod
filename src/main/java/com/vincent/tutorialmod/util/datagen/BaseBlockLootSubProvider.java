package com.vincent.tutorialmod.util.datagen;

import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Set;

public abstract class BaseBlockLootSubProvider extends BlockLootSubProvider {
    protected BaseBlockLootSubProvider(Set<Item> explosionResistant, FeatureFlagSet enabledFeatures, LootTableSubProvider.Context context) {
        super(explosionResistant, enabledFeatures, context);
    }

    protected void addBerry(Block pBlock, Item item) {
        var enchantments = output.lookup(Registries.ENCHANTMENT);
        this.add(pBlock, block -> this.applyExplosionDecay(block, LootTable.lootTable().withPool(LootPool.lootPool().when(MatchBlock.blockMatches(blocks, pBlock, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 3))).add(LootItem.lootTableItem(item)).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))).apply(ApplyBonusCount.addUniformBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))).withPool(LootPool.lootPool().when(MatchBlock.blockMatches(blocks, pBlock, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 2))).add(LootItem.lootTableItem(item)).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))).apply(ApplyBonusCount.addUniformBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE))))));
    }

    protected void addBerry(DeferredBlock<Block> block, DeferredItem<Item> item) {
        addBerry(block.get(), item.get());
    }

    protected void addBerry(DeferredBlock<Block> block, Item item) {
        addBerry(block.get(), item);
    }

    protected void addBerry(Block block, DeferredItem<Item> item) {
        addBerry(block, item.get());
    }

    protected void addCrop(Item harvest, Item seeds, Block cropBlock, IntegerProperty determiningProperty, int maxAge) {
        add(cropBlock, createCropDrops(cropBlock,
                harvest, seeds,
                MatchBlock.blockMatches(blocks, cropBlock,
                        StatePropertiesPredicate.Builder.properties().hasProperty(determiningProperty, maxAge)
        )));
    }

    protected void addCrop(DeferredItem<Item> harvest, Item seeds, Block cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest.get(), seeds, cropBlock, determiningProperty, maxAge);
    }

    protected void addCrop(Item harvest, DeferredItem<Item> seeds, Block cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest, seeds.get(), cropBlock, determiningProperty, maxAge);
    }

    protected void addCrop(Item harvest, Item seeds, DeferredBlock<Block> cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest, seeds, cropBlock.get(), determiningProperty, maxAge);
    }

    protected void addCrop(DeferredItem<Item> harvest, DeferredItem<Item> seeds, Block cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest.get(), seeds.get(), cropBlock, determiningProperty, maxAge);
    }

    protected void addCrop(DeferredItem<Item> harvest, Item seeds, DeferredBlock<Block> cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest.get(), seeds, cropBlock.get(), determiningProperty, maxAge);
    }

    protected void addCrop(Item harvest, DeferredItem<Item> seeds, DeferredBlock<Block> cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest, seeds.get(), cropBlock.get(), determiningProperty, maxAge);
    }

    protected void addCrop(DeferredItem<Item> harvest, DeferredItem<Item> seeds, DeferredBlock<Block> cropBlock, IntegerProperty determiningProperty, int maxAge) {
        addCrop(harvest.get(), seeds.get(), cropBlock.get(), determiningProperty, maxAge);
    }
}
