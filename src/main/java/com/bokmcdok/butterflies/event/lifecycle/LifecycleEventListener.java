package com.bokmcdok.butterflies.event.lifecycle;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.ButterflyInfo;
import com.bokmcdok.butterflies.butterfly_data.ButterflyTrait;
import com.bokmcdok.butterflies.client.gui.screens.inventory.ButterflyFeederScreen;
import com.bokmcdok.butterflies.client.gui.screens.inventory.ButterflyMicroscopeScreen;
import com.bokmcdok.butterflies.registries.DecoratedPotPatternsRegistry;
import com.bokmcdok.butterflies.registries.ItemRegistry;
import com.bokmcdok.butterflies.registries.MenuTypeRegistry;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** Events fired during the overall life cycle of the mod. */
@Mod.EventBusSubscriber(modid = ButterfliesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class LifecycleEventListener {

    /**
     * Common setup event where we register brewing recipes and pottery sherd patterns.
     *
     * @param event The event class.
     */
    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {

        // Check for the poisonous trait
        for (int i = 0; i < ButterflyInfo.TRAITS.length; ++i) {
            if (Arrays.asList(ButterflyInfo.TRAITS[i]).contains(ButterflyTrait.POISONOUS)) {
                BrewingRecipeRegistry.addRecipe(
                        Ingredient.of(
                                PotionUtils.setPotion(
                                        new ItemStack(Items.POTION), Potions.AWKWARD)),
                        Ingredient.of(ItemRegistry.BOTTLED_BUTTERFLIES.get(i).get()),
                        PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.POISON));
            }
        }

        // Butterfly Sherd Pattern.
        Map<Item, ResourceKey<String>> itemToPotTextureMap =
                Maps.newHashMap(DecoratedPotPatterns.ITEM_TO_POT_TEXTURE);
        itemToPotTextureMap.put(
                ItemRegistry.BUTTERFLY_POTTERY_SHERD.get(),
                DecoratedPotPatternsRegistry.BUTTERFLY_POT_PATTERN.getKey());
        DecoratedPotPatterns.ITEM_TO_POT_TEXTURE = itemToPotTextureMap;
    }

    /**
     * Register the screens with their respective menus.
     *
     * @param event The client setup event.
     */
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(
                () ->
                        MenuScreens.register(
                                MenuTypeRegistry.BUTTERFLY_FEEDER_MENU.get(),
                                ButterflyFeederScreen::new));

        event.enqueueWork(
                () ->
                        MenuScreens.register(
                                MenuTypeRegistry.BUTTERFLY_MICROSCOPE_MENU.get(),
                                ButterflyMicroscopeScreen::new));
    }
}
