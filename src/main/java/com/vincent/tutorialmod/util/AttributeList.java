package com.vincent.tutorialmod.util;

import net.minecraft.world.attribute.EnvironmentAttribute;

import java.util.ArrayList;
import java.util.Collections;

record AttributeEntry<T>(EnvironmentAttribute<T> attribute, T value) {
    public static <T> AttributeEntry<T> of(EnvironmentAttribute<T> attribute, T value) {
        return new AttributeEntry<>(attribute, value);
    }
}

public class AttributeList extends ArrayList<AttributeEntry<?>> {
    public <T> AttributeList withEntry(EnvironmentAttribute<T> attribute, T value) {
        this.add(new AttributeEntry<T>(attribute, value));
        return this;
    }
}
