package com.bokmcdok.butterflies.event.entity.player;

import com.bokmcdok.butterflies.ButterfliesMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.NameTagItem;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Holds event listeners for player actions. */
@Mod.EventBusSubscriber(modid = ButterfliesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEventListener {

    /**
     * Called when a player interacts with an entity.
     *
     * @param event The interaction event
     */
    @SubscribeEvent
    public static void onEntityInteractEvent(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Cat cat) {
            Player player = event.getEntity();
            InteractionHand hand = event.getHand();
            ItemStack stack = player.getItemInHand(hand);
            Item item = stack.getItem();
            if (item instanceof NameTagItem) {
                String name = stack.getHoverName().getString();

                //  If the cat is named Snow, then change it to a white cat.
                if ("Snow".equals(name)) {
                    CatVariant variant = BuiltInRegistries.CAT_VARIANT.get(CatVariant.WHITE);
                    if (variant != null) {
                        cat.setVariant(variant);
                    }
                }
            }
        }
    }
}
