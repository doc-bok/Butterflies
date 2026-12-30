package com.bokmcdok.butterflies.registries;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

public record SpeciesRegistrations(
        List<RegistryObject<Item>> butterflyNets,
        List<RegistryObject<Item>> fireproofButterflyNets,
        List<RegistryObject<Item>> butterflyEggs,
        List<RegistryObject<Item>> caterpillars,
        List<RegistryObject<Item>> bottledButterflies,
        List<RegistryObject<Item>> bottledCaterpillars,
        List<RegistryObject<Item>> butterflyScrolls,
        int peacemakerIndex) {}
