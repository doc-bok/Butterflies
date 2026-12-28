package com.bokmcdok.butterflies.butterfly_data;

import java.util.List;
import java.util.Map;

/**
 * Generated code - do not modify. Provides data that needs to be accessed before butterfly data
 * files are loaded.
 */
public class ButterflyInfo {

    // A list of all the species in the mod.
    private static final String[] SPECIES = {
        "admiral",
        "bluemoon",
        "buckeye",
        "cabbage",
        "chalkhill",
        "christmas",
        "clipper",
        "clipperblack",
        "clipperblue",
        "clipperbrown",
        "clippercyan",
        "clippergray",
        "clippergreen",
        "clipperlightgray",
        "clipperlime",
        "clippermagenta",
        "clipperorange",
        "clipperpink",
        "clipperpurple",
        "clipperred",
        "clipperwhite",
        "clipperyellow",
        "commander",
        "common-crow",
        "common-mime",
        "common",
        "commonbirdwing",
        "commongrassyellow",
        "emperor",
        "forester",
        "glasswing",
        "green-skirt-baron",
        "hairstreak",
        "heath",
        "longwing",
        "monarch",
        "morpho",
        "peacock-pansy-dry",
        "peacock",
        "psyche",
        "rainbow",
        "smile",
        "swallowtail",
        "bluemoonmale",
        "commongrassyellow-dry",
        "peacock-pansy-aged",
        "peacock-pansy-wet",
        "atlas",
        "carpet",
        "case-bearing-clothes",
        "cecropia",
        "clearwing-hummingbird",
        "clothes",
        "codling",
        "diamondback",
        "domestic_silk",
        "hummingbird",
        "indianmeal",
        "luna",
        "oak-silk",
        "orizaba",
        "peppered",
        "spongy",
        "white-lined-sphinx",
        "spongymale",
        "effect",
        "ice",
        "lava",
        "light",
        "obsidian",
        "peacemaker",
    };

    // Traits for each butterfly. Species with no traits are omitted.
    private static final Map<String, List<ButterflyTrait>> TRAITS =
            Map.ofEntries(
                    Map.entry("christmas", List.of(ButterflyTrait.CHRISTMASSY)),
                    Map.entry(
                            "common-crow",
                            List.of(ButterflyTrait.INEDIBLE, ButterflyTrait.POISONOUS)),
                    Map.entry("common-mime", List.of(ButterflyTrait.MIMICRY)),
                    Map.entry("forester", List.of(ButterflyTrait.CATFRIEND)),
                    Map.entry("heath", List.of(ButterflyTrait.MOTHWANDERER)),
                    Map.entry("monarch", List.of(ButterflyTrait.POISONOUS)),
                    Map.entry("psyche", List.of(ButterflyTrait.ICY)),
                    Map.entry("smile", List.of(ButterflyTrait.FEARLESS)),
                    Map.entry("atlas", List.of(ButterflyTrait.INEDIBLE, ButterflyTrait.SILK)),
                    Map.entry("carpet", List.of(ButterflyTrait.SILK)),
                    Map.entry("cecropia", List.of(ButterflyTrait.SILK)),
                    Map.entry("domestic_silk", List.of(ButterflyTrait.SILK)),
                    Map.entry("oak-silk", List.of(ButterflyTrait.SILK)),
                    Map.entry("orizaba", List.of(ButterflyTrait.SILK)),
                    Map.entry("effect", List.of(ButterflyTrait.ICY)),
                    Map.entry("ice", List.of(ButterflyTrait.ICY)),
                    Map.entry("lava", List.of(ButterflyTrait.LAVA)),
                    Map.entry("obsidian", List.of(ButterflyTrait.TOUGH)),
                    Map.entry("peacemaker", List.of(ButterflyTrait.PEACEMAKER)));

    // Model types that differ from the default (BASE).
    private static final Map<String, ButterflyModelType> MODEL_TYPES =
            Map.ofEntries(
                    Map.entry("psyche", ButterflyModelType.DETAILED),
                    Map.entry("atlas", ButterflyModelType.DETAILED),
                    Map.entry("cecropia", ButterflyModelType.DETAILED),
                    Map.entry("clearwing-hummingbird", ButterflyModelType.HUMMINGBIRD),
                    Map.entry("hummingbird", ButterflyModelType.HUMMINGBIRD),
                    Map.entry("white-lined-sphinx", ButterflyModelType.HUMMINGBIRD),
                    Map.entry("effect", ButterflyModelType.GLOW),
                    Map.entry("ice", ButterflyModelType.GLOW),
                    Map.entry("lava", ButterflyModelType.GLOW),
                    Map.entry("light", ButterflyModelType.GLOW));

    public static String getSpecies(int index) {
        return SPECIES[index];
    }

    public static List<ButterflyTrait> getTraits(String species) {
        return TRAITS.getOrDefault(species, List.of());
    }

    public static List<ButterflyTrait> getTraits(int index) {
        return getTraits(SPECIES[index]);
    }

    public static ButterflyModelType getModelType(String species) {
        return MODEL_TYPES.getOrDefault(species, ButterflyModelType.BASE);
    }

    public static ButterflyModelType getModelType(int index) {
        return getModelType(SPECIES[index]);
    }

    public static int getNumSpecies() {
        return SPECIES.length;
    }
}
