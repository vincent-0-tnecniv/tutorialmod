package com.vincent.tutorialmod.item.custom;

import net.minecraft.world.item.Item;

public abstract class WarturtleArmorItem extends Item {
    public WarturtleArmorItem(Properties properties) {
        super(properties);
    }

    public abstract int getDefense();
}
