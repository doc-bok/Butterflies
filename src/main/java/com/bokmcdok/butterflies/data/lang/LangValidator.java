package com.bokmcdok.butterflies.data.lang;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

/** A validator to help detect missing language strings. */
public class LangValidator implements DataProvider {
    private final ExistingFileHelper helper;

    // Some items use custom translation strings, so ignore these.
    private static final List<String> IGNORE_LIST =
            List.of(
                    "item.butterflies.butterfly_net_",
                    "item.butterflies.caterpillar_",
                    "item.butterflies.butterfly_scroll_",
                    "item.butterflies.fireproof_butterfly_net",
                    "entity.butterflies.butterfly_scroll");

    /**
     * Construction.
     *
     * @param helper A helper to access existing files.
     */
    public LangValidator(ExistingFileHelper helper) {
        this.helper = helper;
    }

    /**
     * Simply returns the name of the validator.
     *
     * @return "Lang validator"
     */
    @NotNull
    @Override
    public String getName() {
        return "Lang validator";
    }

    /**
     * Run: Checks for any missing translation strings for items, blocks, entities.
     *
     * @param cache The currently cached output.
     * @return A completed future.
     */
    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        Set<String> keys;
        ResourceLocation lang = new ResourceLocation(ButterfliesMod.MOD_ID, "en_us");
        try (Reader reader =
                new InputStreamReader(
                        helper.getResource(lang, PackType.CLIENT_RESOURCES, ".json", "lang").open(),
                        StandardCharsets.UTF_8)) {
            keys = JsonParser.parseReader(reader).getAsJsonObject().keySet();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        List<String> missing = new ArrayList<>();
        ForgeRegistries.ITEMS
                .getEntries()
                .forEach(
                        e ->
                                check(
                                        missing,
                                        keys,
                                        e.getKey().location(),
                                        e.getValue().getDescriptionId()));
        ForgeRegistries.BLOCKS
                .getEntries()
                .forEach(
                        e ->
                                check(
                                        missing,
                                        keys,
                                        e.getKey().location(),
                                        e.getValue().getDescriptionId()));
        ForgeRegistries.ENTITY_TYPES
                .getEntries()
                .forEach(
                        e ->
                                check(
                                        missing,
                                        keys,
                                        e.getKey().location(),
                                        e.getValue().getDescriptionId()));

        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing lang keys: " + missing);
        }

        return CompletableFuture.completedFuture(null);
    }

    /**
     * Check if a specific localization string exists.
     *
     * @param missing The current list of missing strings.
     * @param keys The list of keys in the lang file.
     * @param id The Mod ID of the string we are checking.
     * @param key The key for the string we are checking.
     */
    private static void check(
            List<String> missing, Set<String> keys, ResourceLocation id, String key) {
        for (String i : IGNORE_LIST) {
            if (key.contains(i)) {
                return;
            }
        }

        if (id.getNamespace().equals(ButterfliesMod.MOD_ID) && !keys.contains(key)) {
            missing.add(key);
        }
    }
}
