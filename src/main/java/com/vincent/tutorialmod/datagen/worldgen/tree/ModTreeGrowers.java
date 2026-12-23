package com.vincent.tutorialmod.datagen.worldgen.tree;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.datagen.worldgen.ModFeatures;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

public class ModTreeGrowers {
    public static final TreeGrower DRIFTWOOD = new TreeGrower(TutorialMod.MOD_ID + ":driftwood",
            WeightedList.of(ModFeatures.DRIFTWOOD_KEY),
            WeightedList.of(),
            WeightedList.of(),
            null
    );
}
