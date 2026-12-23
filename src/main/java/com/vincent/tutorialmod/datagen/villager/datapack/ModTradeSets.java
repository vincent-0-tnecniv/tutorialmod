package com.vincent.tutorialmod.datagen.villager.datapack;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.tags.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Optional;

public class ModTradeSets {

    public static final ResourceKey<TradeSet> KAUPENGER_LEVEL_1 = create("kaupenger/level_1");
    public static final ResourceKey<TradeSet> KAUPENGER_LEVEL_2 = create("kaupenger/level_2");

    public static void bootstrap(BootstrapContext<TradeSet> context) {
        register(context, KAUPENGER_LEVEL_1, ModTags.Trades.KAUPENGER_LEVEL_1);
        register(context, KAUPENGER_LEVEL_2, ModTags.Trades.KAUPENGER_LEVEL_2);
    }

    private static ResourceKey<TradeSet> create(final String id) {
        return ResourceKey.create(Registries.TRADE_SET, Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, id));
    }

    public static Holder.Reference<TradeSet> register(final BootstrapContext<TradeSet> context,
                                                      final ResourceKey<TradeSet> key, final TagKey<VillagerTrade> tag) {
        return register(context, key, tag, ContextIntProviders.exactly(2));
    }

    public static Holder.Reference<TradeSet> register(final BootstrapContext<TradeSet> context, final ResourceKey<TradeSet> key,
                                                      final TagKey<VillagerTrade> tag, final Holder<ContextIntProvider> numberProvider) {
        return context.register(key, new TradeSet(context.lookup(Registries.VILLAGER_TRADE).getOrThrow(tag),
                numberProvider, false, Optional.of(key.identifier().withPrefix("trade_set/"))));
    }

}
