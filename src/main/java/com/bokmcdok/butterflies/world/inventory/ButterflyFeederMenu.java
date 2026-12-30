package com.bokmcdok.butterflies.world.inventory;

import com.bokmcdok.butterflies.registries.MenuTypeRegistry;
import com.bokmcdok.butterflies.registries.TagRegistry;
import com.bokmcdok.butterflies.world.block.entity.ButterflyFeederEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** The menu for a butterfly feeder. */
public class ButterflyFeederMenu extends AbstractContainerMenu {

    // Feeder slot position.
    private static final int FEEDER_SLOT_X = 80;
    private static final int FEEDER_SLOT_Y = 17;

    // Inventory position.
    private static final int INV_X = 8;
    private static final int INV_Y = 47;

    // Hotbar position.
    private static final int HOTBAR_Y = 105;

    // Size of an item slot.
    private static final int SLOT_SIZE = 18;

    // The container the menu is interfacing with.
    private final Container feeder;

    /**
     * Client constructor.
     *
     * @param containerId The ID of the container.
     * @param playerInventory The player's inventory.
     */
    public ButterflyFeederMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(1));
    }

    /**
     * Server constructor.
     *
     * @param containerId The ID of the container.
     * @param playerInventory The player's inventory.
     * @param container The container for the feeder.
     */
    public ButterflyFeederMenu(int containerId, Inventory playerInventory, Container container) {
        super(MenuTypeRegistry.BUTTERFLY_FEEDER_MENU.get(), containerId);

        checkContainerSize(container, ButterflyFeederEntity.CONTAINER_SIZE);

        this.feeder = container;
        container.startOpen(playerInventory.player);

        this.addSlot(
                new FilteredSlot(
                        container,
                        0,
                        FEEDER_SLOT_X,
                        FEEDER_SLOT_Y,
                        s -> s.is(TagRegistry.BUTTERFLY_FOOD)));

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(
                        new Slot(
                                playerInventory,
                                column + row * 9 + 9,
                                INV_X + column * SLOT_SIZE,
                                row * SLOT_SIZE + INV_Y));
            }
        }

        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(playerInventory, column, INV_X + column * SLOT_SIZE, HOTBAR_Y));
        }
    }

    /**
     * Called when a stack is shift-clicked.
     *
     * @param player The player interacting with the menu.
     * @param slotIndex The slot that was shift-clicked.
     * @return The item stack that was moved.
     */
    @NotNull
    @Override
    public ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack item = slot.getItem();
            result = item.copy();

            if (slotIndex < this.feeder.getContainerSize()) {
                if (!this.moveItemStackTo(
                        item, this.feeder.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(item, 0, this.feeder.getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    /**
     * Called when the block entity is removed.
     *
     * @param player The player interacting with the menu.
     */
    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.feeder.stopOpen(player);
    }

    /**
     * Check the block entity is still valid.
     *
     * @param player The player interacting with the menu.
     * @return TRUE if the block is still valid.
     */
    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.feeder.stillValid(player);
    }
}
