package com.vincent.tutorialmod.datagen.loot;

import com.vincent.tutorialmod.TutorialMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ModGlobalLootTableModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootTableModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, TutorialMod.MOD_ID);
    }

    @Override
    protected void start() {

        var blocks = registries.lookupOrThrow(Registries.BLOCK);

        simpleBlockDrop("onion_seeds_from_grass",
                List.of(Blocks.TALL_GRASS, Blocks.SHORT_GRASS),
        ModExtraLootProvider.ONION_SEEDS, 10);

        dropByLootTable("metal_detector_from_jungle_temple",
                Identifier.withDefaultNamespace("chests/jungle_temple"),
        ModExtraLootProvider.METAL_DETECTOR_FOUND, 10);

        dropByLootTable("raw_azurite_from_creeper",
                Identifier.withDefaultNamespace("entities/creeper"),
                ModExtraLootProvider.RAW_AZURITE, 10);
    }

    private void simpleBlockDrop(String modifier, Block droppingBlock, ResourceKey<LootTable> key, int priority) {
        this.add(modifier,
                new AddTableLootModifier(Optional.of(Holder.direct(
                        MatchBlock.blockMatches(registries.lookupOrThrow(Registries.BLOCK), droppingBlock).build()
                )), priority, key));
    }

    private void simpleBlockDrop(String modifier, List<Block> droppingBlocks, ResourceKey<LootTable> key, int priority) {
        for (Block block : droppingBlocks) {
            simpleBlockDrop(modifier, block, key, priority);
        }
    }

    private void dropByLootTable(String modifier, Identifier lootTableId, ResourceKey<LootTable> lootTable, int priority) {
        this.add(modifier,
                new AddTableLootModifier(Optional.of(Holder.direct(
                        new LootTableIdCondition.Builder(lootTableId).build()
                )), priority, lootTable)
        );
    }

    private void dropByLootTable(String modifier, List<Identifier> lootTableId, ResourceKey<LootTable> lootTable, int priority) {
        for (Identifier id : lootTableId) {
            dropByLootTable(modifier, id, lootTable, priority);
        }
    }
}
