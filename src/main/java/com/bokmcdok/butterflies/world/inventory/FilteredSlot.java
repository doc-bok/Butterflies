package com.bokmcdok.butterflies.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/**
 * A slot that filters based on an item predicate.
 */
public class FilteredSlot extends Slot {

    private final Predicate<ItemStack> filter;

    /**
     * Constructs a new filtered slot.
     * @param container The container this slot belongs to.
     * @param index The index of the slot.
     * @param x The x-position of the slot.
     * @param y The y-position of the slot.
     * @param filter The predicate to filter items.
     */
    public FilteredSlot(Container container,
                        int index,
                        int x,
                        int y,
                        Predicate<ItemStack> filter) {
        super(container, index, x, y);
        this.filter = filter;
    }

    /**
     * Applies the filter when a player attempts to place an item in the slot.
     * @param stack The item stack being placed.
     * @return True if the slot accepts the item.
     */
    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return filter.test(stack);
    }
}
