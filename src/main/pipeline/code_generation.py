from typing import Any
from .config import Config

class CodeGenerator:
    def __init__(self, config: Config):
        self.config = config
        self.logger = config.logger

    @staticmethod
    def _write_traits_map(out, all_species, species_data):
        entries = []
        for species in all_species:
            traits = (species_data.get(species) or {}).get("traits")
            if traits:
                values = ", ".join(f"ButterflyTrait.{t.upper()}" for t in traits)
                entries.append(f'            Map.entry("{species}", List.of({values}))')

        out.write("    // Traits for each butterfly. Species with no traits are omitted.\n")
        out.write("    private static final Map<String, List<ButterflyTrait>> TRAITS = Map.ofEntries(\n")
        out.write(",\n".join(entries))
        out.write(");\n\n")

    @staticmethod
    def _write_model_overrides(out, all_species, species_data):
        entries = []
        for species in all_species:
            model = (species_data.get(species) or {}).get("model")
            if model and model.upper() != "BASE":
                entries.append(f'            Map.entry("{species}", ButterflyModelType.{model.upper()})')

        out.write("    // Model types that differ from the default (BASE).\n")
        out.write("    private static final Map<String, ButterflyModelType> MODEL_TYPES = Map.ofEntries(\n")
        out.write(",\n".join(entries))
        out.write(");\n\n")


    def generate_code(self, all_species: list[str], species_data: dict[str, dict | None | dict[Any, Any]]) -> None:
        """
        Generate the Java source file ButterflyInfo.java containing
        species arrays and traits arrays used by your mod code.
        """
        self.logger.info(f"Generating Java code file at {self.config.CODE_GENERATION}")

        with open(self.config.CODE_GENERATION, "w", encoding="utf8") as out:
            # Write the java package and class header
            out.write(
                "package com.bokmcdok.butterflies.butterfly_data;\n\n"
                "import java.util.List;\n"
                "import java.util.Map;\n\n"
                "/**\n"
                " * Generated code - do not modify. Provides data that needs to be accessed before butterfly data\n"
                " * files are loaded.\n"
                " */\n"
                "public class ButterflyInfo {\n"
                "\n"
                "    // A list of all the species in the mod.\n"
                "    private static final String[] SPECIES = {\n"
            )
            for name in all_species:
                out.write(f'        "{name}",\n')
            out.write("    };\n\n")

            self._write_traits_map(out, all_species, species_data)
            self._write_model_overrides(out, all_species, species_data)

            out.write(
                "    public static String getSpecies(int index) {\n"
                "        return SPECIES[index];\n"
                "    }\n\n"
                "    public static List<ButterflyTrait> getTraits(String species) {\n"
                "        return TRAITS.getOrDefault(species, List.of());\n"
                "    }\n\n"
                "    public static List<ButterflyTrait> getTraits(int index) {\n"
                "        return getTraits(SPECIES[index]);\n"
                "    }\n\n"
                "    public static ButterflyModelType getModelType(String species) {\n"
                "        return MODEL_TYPES.getOrDefault(species, ButterflyModelType.BASE);\n"
                "    }\n\n"
                "    public static ButterflyModelType getModelType(int index) {\n"
                "        return getModelType(SPECIES[index]);\n"
                "    }\n"
                "}\n\n"
                "public static ButterflyModelType getNumSpecies() {\n"
                "   return SPECIES.length;\n"
                "}\n"
            )

        self.logger.info("Java code generation complete.")
