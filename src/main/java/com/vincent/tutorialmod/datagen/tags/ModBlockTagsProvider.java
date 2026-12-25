package com.vincent.tutorialmod.datagen.tags;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.block.ModBlocks;
import com.vincent.tutorialmod.tags.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, TutorialMod.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.AZURITE_BLOCK.key())
                .add(ModBlocks.RAW_AZURITE_BLOCK.key())
                .add(ModBlocks.AZURITE_ORE.key())
                .add(ModBlocks.AZURITE_NETHER_ORE.key())
                .add(ModBlocks.AZURITE_DEEPSLATE_ORE.key())
                .add(ModBlocks.AZURITE_END_ORE.key())
                .add(ModBlocks.MAGIC_BLOCK.key())
                .add(ModBlocks.AZURITE_STAIRS.key())
                .add(ModBlocks.AZURITE_SLAB.key())
                .add(ModBlocks.PEDESTAL_BLOCK.key())
                .add(ModBlocks.CRYSTALLIZER.key());

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.AZURITE_DEEPSLATE_ORE.key());

        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.AZURITE_NETHER_ORE.key());

        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
                .add(ModBlocks.AZURITE_END_ORE.key());

        tag(ModTags.Blocks.METAL_DETECTABLES)
                .addTag(Tags.BlockItems.ORES.block())
                .add(ModBlocks.AZURITE_ORE.key())
                .add(ModBlocks.AZURITE_DEEPSLATE_ORE.key())
                .add(ModBlocks.AZURITE_END_ORE.key())
                .add(ModBlocks.AZURITE_NETHER_ORE.key());

        // adding to non-block block sets is not STRICTLY necessary
        // however, still good to add as convention so that other mods, if needed,
        //  support the use of the non-block blocks
        tag(BlockTags.STAIRS)
                .add(ModBlocks.AZURITE_STAIRS.key());
        tag(BlockTags.SLABS)
                .add(ModBlocks.AZURITE_SLAB.key());
        tag(BlockTags.PRESSURE_PLATES)
                .add(ModBlocks.AZURITE_PRESSURE_PLATE.key());
        tag(BlockTags.BUTTONS)
                .add(ModBlocks.AZURITE_BUTTON.key());
        tag(BlockTags.DOORS)
                .add(ModBlocks.AZURITE_DOOR.key());
        tag(BlockTags.TRAPDOORS)
                .add(ModBlocks.AZURITE_TRAPDOOR.key());

        // For a block family, these are MANDATORY
//        tag(BlockTags.WOODEN_FENCES)
//                .add(ModBlocks.AZURITE_FENCE));
        // For wooden fences, the above tag is needed as they don't connect to those that aren't
        tag(BlockTags.FENCES)
                .add(ModBlocks.AZURITE_FENCE.key());
        tag(BlockTags.FENCE_GATES)
                .add(ModBlocks.AZURITE_FENCE_GATE.key());
        tag(BlockTags.WALLS)
                .add(ModBlocks.AZURITE_WALL.key());

        tag(ModTags.Blocks.NEEDS_AZURITE_TOOL)
                .add(ModBlocks.MAGIC_BLOCK.key())
                .addTag(BlockTags.NEEDS_IRON_TOOL);

        tag(ModTags.Blocks.INCORRECT_FOR_AZURITE_TOOL)
                .remove(ModBlocks.MAGIC_BLOCK.key())
                .addTag(BlockTags.INCORRECT_FOR_IRON_TOOL);

        tag(BlockTags.CROPS)
                .add(ModBlocks.ONION_CROP.key());
        // make blocks placable on farmland
        
        tag(BlockTags.LEAVES)
                .add(ModBlocks.DRIFTWOOD_LEAVES.key());
        tag(BlockTags.PLANKS)
                .add(ModBlocks.DRIFTWOOD_PLANKS.key());
        tag(BlockItemTags.LOGS_THAT_BURN.block())
                .add(ModBlocks.DRIFTWOOD_LOG.key())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_LOG.key())
                .add(ModBlocks.DRIFTWOOD_WOOD.key())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.key());
        tag(BlockTags.FLOWER_POTS)
                .add(ModBlocks.POTTED_DRIFTWOOD_SAPLING.key());
    }

    // Use these methods for any adding of vanilla blocks

    protected void addToTag(TagKey<Block> tag, Block block) {
        ResourceKey<Block> key = block.builtInRegistryHolder().key();
        tag(tag).add(key);
    }

    protected void addToTag(TagKey<Block> tag, List<Block> blocks) {
        for(Block block : blocks) {
            addToTag(tag, block);
        }
    }
}
