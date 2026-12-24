package com.vincent.tutorialmod.menu.custom;

import com.mojang.datafixers.util.Pair;
import com.vincent.tutorialmod.entity.custom.Warturtle;
import com.vincent.tutorialmod.item.custom.WarturtleArmorItem;
import com.vincent.tutorialmod.menu.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.UUID;

public class WarturtleMenu extends AbstractContainerMenu {
    private final Container warturtleContainer;
    public Warturtle warturtle;

//    private static final List<Integer> xValues = List.of(8, 44);
    private static final List<Pair<Integer, Integer>> coords = List.of(Pair.of(72, 27), Pair.of(72, 45), Pair.of(72, 63));

    public static WarturtleMenu create(int i, Inventory inventory, FriendlyByteBuf data) {
        UUID uuid = data.readUUID();
        List<Warturtle> turtles = inventory.player.level().getEntitiesOfClass(Warturtle.class,
                inventory.player.getBoundingBox().inflate(16), test -> test.getUUID().equals(uuid));
        Warturtle turtle = turtles.isEmpty() ? null : turtles.getFirst();
        return new WarturtleMenu(i, inventory, new SimpleContainer(28), turtle, 4);
    }

    public WarturtleMenu(int containerId, Inventory inventory, Container warturtleContainer, final Warturtle warturtle, int columns) {
        super(ModMenuTypes.WARTURTLE_MENU.get(), containerId);
        this.warturtleContainer = warturtleContainer;
        this.warturtle = warturtle;
        warturtleContainer.startOpen(inventory.player);

        addSlot(new Slot(warturtleContainer, 0, 8, 63) {
            @Override public boolean mayPlace(ItemStack itemStack) { return itemStack.getItem() instanceof WarturtleArmorItem; }
        });
        addSlot(new Slot(warturtleContainer, 1, 44, 63) {
            @Override public boolean mayPlace(ItemStack itemStack) { return warturtle.hasArmorOn() && itemStack.is(ItemTags.WOOL_CARPETS); }
        });

        addSlot(new Slot(warturtleContainer, 2, 72, 27) {
            @Override
            public boolean mayPlace(ItemStack itemStack) { return itemStack.is(Items.CHEST); }

            @Override
            public boolean mayPickup(Player player) { return !warturtle.hasT2Chest(); }

            @Override
            public int getMaxStackSize() { return 1; }
        });

        addSlot(new Slot(warturtleContainer, 3, 72, 45) {
            @Override
            public boolean mayPlace(ItemStack itemStack) { return itemStack.is(Items.CHEST) && warturtle.hasT1Chest(); }

            @Override
            public boolean mayPickup(Player player) { return !warturtle.hasT3Chest(); }

            @Override
            public int getMaxStackSize() { return 1; }
        });

        addSlot(new Slot(warturtleContainer, 4, 72, 63) {
            @Override
            public boolean mayPlace(ItemStack itemStack) { return itemStack.is(Items.CHEST) && warturtle.hasT2Chest(); }

            @Override
            public int getMaxStackSize() { return 1; }
        });

        if (columns > 0) {
            for (int l = 0; l < columns; l++)
                this.addSlot(new Slot(warturtleContainer, 5 + l, 98 + l * 18, 27) {
                    @Override
                    public boolean isActive() { return warturtle.hasT1Chest(); }
                });

            for (int l = 0; l < columns; l++)
                this.addSlot(new Slot(warturtleContainer, 5 + l + columns, 98 + l * 18, 27 + 18){
                    @Override
                    public boolean isActive() { return warturtle.hasT2Chest(); }
                });

            for (int l = 0; l < columns; l++)
                this.addSlot(new Slot(warturtleContainer, 5 + l + 2 * columns, 98 + l * 18, 27 + 2 * 18){
                    @Override
                    public boolean isActive() { return warturtle.hasT3Chest(); }
                });
        }

        for (int i1 = 0; i1 < 3; i1++)
            for (int k1 = 0; k1 < 9; k1++)
                this.addSlot(new Slot(inventory, k1 + i1 * 9 + 9, 8 + k1 * 18, 102 + i1 * 18 + -18));

        for (int j1 = 0; j1 < 9; j1++)
            this.addSlot(new Slot(inventory, j1, 8 + j1 * 18, 142));
    }

//    public WarturtleMenu(@Nullable MenuType<?> menuType, int containerId) {
//        super(menuType, containerId);
//    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemstack = itemStack1.copy();
            int i = this.warturtleContainer.getContainerSize() + 1;
            if (index < i) {
                if (!this.moveItemStackTo(itemStack1, i, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(1).mayPlace(itemStack1) && !this.getSlot(1).hasItem()) {
                if (!this.moveItemStackTo(itemStack1, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.getSlot(0).mayPlace(itemStack1)) {
                if (!this.moveItemStackTo(itemStack1, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i <= 1 || !this.moveItemStackTo(itemStack1, 2, i, false)) {
                int j = i + 27;
                int k = j + 9;
                if (index >= j && index < k) {
                    if (!this.moveItemStackTo(itemStack1, i, j, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= i && index < j) {
                    if (!this.moveItemStackTo(itemStack1, j, k, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack1, j, j, false)) {
                    return ItemStack.EMPTY;
                }

                return ItemStack.EMPTY;
            }

            if (itemStack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return !this.warturtle.hasInventoryChanged(this.warturtleContainer)
                && this.warturtleContainer.stillValid(player)
                && this.warturtle.isAlive()
                && player.isWithinEntityInteractionRange(this.warturtle, 4);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.warturtleContainer.stopOpen(player);
    }
}
