package com.vincent.tutorialmod.datagen.recipe;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.block.ModBlocks;
import com.vincent.tutorialmod.datagen.recipe.custom.CrystallizerRecipeBuilder;
import com.vincent.tutorialmod.item.ModItems;
import com.vincent.tutorialmod.potion.ModPotions;
import com.vincent.tutorialmod.tags.ModTags;
import com.vincent.tutorialmod.util.datagen.BaseRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.data.recipes.BrewingRecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

//@SubscribeEvent
//public static void onBrewingRecipeRegister(RegisterBrewingRecipesEvent event) {
//    PotionBrewing.Builder builder = event.getBuilder();
//
//    builder.addMix(Potions.AWKWARD, Items.DIRT, ModPotions.STINKY_POTION);
//    builder.addMix(ModPotions.STINKY_POTION, Items.REDSTONE, ModPotions.STINKY_LONG_POTION);
//    builder.addMix(ModPotions.STINKY_POTION, Items.GLOWSTONE_DUST, ModPotions.STINKY_STRONG_POTION);
//}

public class ModRecipeProvider extends BaseRecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeContext, BootstrapContext<Advancement> advancementContext) {
        super(recipeContext, advancementContext);
    }

    public static MultiRegistryBootstrap create() {
        return RecipeProvider.asBootstrap(ModRecipeProvider::new);
    }

    @Override
    public void buildRecipes() {
        registerBlockToItemRecipes(ModBlocks.AZURITE_BLOCK, ModItems.AZURITE, "azurite");
        registerBlockToItemRecipes(ModBlocks.RAW_AZURITE_BLOCK, ModItems.RAW_AZURITE, "raw_azurite");

        List<ItemLike> AZURITE_SMELTABLES = List.of(ModItems.RAW_AZURITE,
                ModBlocks.AZURITE_ORE, ModBlocks.AZURITE_DEEPSLATE_ORE,
                ModBlocks.AZURITE_END_ORE, ModBlocks.AZURITE_NETHER_ORE);

        oreSmelting(AZURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, ModItems.AZURITE.get(),
                0.25f, 200, "azurite");
        oreBlasting(AZURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, ModItems.AZURITE.get(),
                0.25f, 100, "azurite");

        oreSmelting(List.of(ModBlocks.RAW_AZURITE_BLOCK), RecipeCategory.MISC, CookingBookCategory.MISC, ModBlocks.AZURITE_BLOCK.get(),
                2.25f, 1800, "azurite");
        oreBlasting(List.of(ModBlocks.RAW_AZURITE_BLOCK), RecipeCategory.MISC, CookingBookCategory.MISC, ModBlocks.AZURITE_BLOCK.get(),
                2.25f, 900, "azurite");

        stairs(ModBlocks.AZURITE_STAIRS, ModBlocks.AZURITE_BLOCK, "azurite");
        slab(ModBlocks.AZURITE_SLAB, ModBlocks.AZURITE_BLOCK, "azurite");
        button(ModBlocks.AZURITE_BUTTON, ModBlocks.AZURITE_BLOCK, "azurite");
        pressurePlate(ModBlocks.AZURITE_PRESSURE_PLATE, ModBlocks.AZURITE_BLOCK, "azurite");
        fence(ModBlocks.AZURITE_FENCE, ModBlocks.AZURITE_BLOCK, "azurite");
        fenceGate(ModBlocks.AZURITE_FENCE_GATE, ModBlocks.AZURITE_BLOCK, "azurite");
        wall(ModBlocks.AZURITE_WALL, ModBlocks.AZURITE_BLOCK,  "azurite");
        door(ModBlocks.AZURITE_DOOR, ModBlocks.AZURITE_BLOCK, "azurite");
        trapdoor(ModBlocks.AZURITE_TRAPDOOR, ModBlocks.AZURITE_BLOCK, "azurite");

        allTools(ModItems.AZURITE_SWORD, ModItems.AZURITE_PICKAXE, ModItems.AZURITE_AXE,
                ModItems.AZURITE_SHOVEL, ModItems.AZURITE_HOE, ModItems.AZURITE_SPEAR,
                ModItems.AZURITE, null);

        allArmor(ModItems.AZURITE_HELMET, ModItems.AZURITE_CHESTPLATE,
                ModItems.AZURITE_LEGGINGS, ModItems.AZURITE_BOOTS,
                ModItems.AZURITE);

        createCrystallizerRecipe(Items.STICK, Items.END_ROD, 2, output);
        createCrystallizerRecipe(Blocks.DIRT, Items.NETHER_STAR, output);
        createCrystallizerRecipe(ModItems.RAW_AZURITE, ModItems.AZURITE, 3, output);
        createCrystallizerRecipe(ModItems.GOJI_BERRIES, ModItems.END_FIRE_STARTER, 4, output);
        createCrystallizerRecipe(Items.REDSTONE, ModItems.DATA_TABLET, output);

        woodFromLogs(ModBlocks.DRIFTWOOD_WOOD, ModBlocks.DRIFTWOOD_LOG);
        woodFromLogs(ModBlocks.STRIPPED_DRIFTWOOD_WOOD, ModBlocks.STRIPPED_DRIFTWOOD_LOG);

        planksFromLog(ModBlocks.DRIFTWOOD_PLANKS, ModTags.Items.DRIFTWOOD_LOGS, 4);

        for (Item potion : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            BrewingRecipeBuilder.brewingMix(potion, Potions.AWKWARD, Blocks.DIRT.asItem(), ModPotions.STINKY_POTION)
                    .save(output, TutorialMod.MOD_ID + ":brewing/" + getItemName(potion) + "_awkward_dirt");
        }
    }

    private void createCrystallizerRecipe(RecipeCategory category, ItemLike ingredient, ItemLike result, int count, RecipeOutput output) {
        CrystallizerRecipeBuilder.create(category, Ingredient.of(ingredient), result, count)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(output);
    }

    private void createCrystallizerRecipe(RecipeCategory category, ItemLike ingredient, ItemLike result, RecipeOutput output) {
        CrystallizerRecipeBuilder.create(category, Ingredient.of(ingredient), result)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(output);
    }

    private void createCrystallizerRecipe(ItemLike ingredient, ItemLike result, int count, RecipeOutput output) {
        createCrystallizerRecipe(RecipeCategory.MISC, ingredient, result, count, output);
    }

    private void createCrystallizerRecipe(ItemLike ingredient, ItemLike result, RecipeOutput output) {
        createCrystallizerRecipe(RecipeCategory.MISC, ingredient, result, output);
    }
}
