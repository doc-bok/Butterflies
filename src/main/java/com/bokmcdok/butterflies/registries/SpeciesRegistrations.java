package com.bokmcdok.butterflies.registries;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public record SpeciesRegistrations(
        List<DeferredItem<Item>> butterflyNets,
        List<DeferredItem<Item>> fireproofButterflyNets,
        List<DeferredItem<Item>> butterflyEggs,
        List<DeferredItem<Item>> caterpillars,
        List<DeferredItem<Item>> bottledButterflies,
        List<DeferredItem<Item>> bottledCaterpillars,
        List<DeferredItem<Item>> butterflyScrolls,
        int peacemakerIndex) {
}
