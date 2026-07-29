package dev.upphorattexistera.shuttlejs.wrapper;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

public final class JSItemStack {

    private final ItemStack handle;

    public JSItemStack(ItemStack handle) {
        this.handle = handle;
    }

    public ItemStack raw() {
        return handle;
    }

    /** e.g. "minecraft:diamond_sword" */
    public String getId() {
        return BuiltInRegistries.ITEM.getKey(handle.getItem()).toString();
    }

    public boolean is(String itemId) {
        return getId().equals(itemId);
    }

    public int getCount() {
        return handle.getCount();
    }

    public boolean isEmpty() {
        return handle.isEmpty();
    }
}
