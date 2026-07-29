package dev.upphorattexistera.shuttlejs.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * JS side:
 *   Registry.item("ruby")
 *       .stackSize(16)
 *       .rarity("rare")
 *       .register();
 *
 * Registers immediately (not deferred) — safe because this object only
 * ever exists in the STARTUP-phase scope, which runs once, synchronously,
 * before ModInitializer returns and before registries freeze. Don't reuse
 * this class for SERVER/CLIENT scopes.
 *
 * NOTE: same disclaimer as everywhere else — Item.Properties method names
 * (stacksTo, durability, fireResistant, rarity) are my best understanding
 * of 26.1.2 official mappings, not yet compiler-verified by me.
 */
public final class ItemBuilder {

    private final String modId;
    private final String id;
    private Item.Properties properties = new Item.Properties();

    public ItemBuilder(String modId, String id) {
        this.modId = modId;
        this.id = id;
    }

    public ItemBuilder stackSize(int size) {
        properties = properties.stacksTo(size);
        return this;
    }

    public ItemBuilder maxDamage(int durability) {
        properties = properties.durability(durability);
        return this;
    }

    public ItemBuilder fireResistant() {
        properties = properties.fireResistant();
        return this;
    }

    /** e.g. "common" | "uncommon" | "rare" | "epic" */
    public ItemBuilder rarity(String rarity) {
        properties = properties.rarity(Rarity.valueOf(rarity.toUpperCase()));
        return this;
    }

    /** Builds the Item, registers it, returns its Identifier as a string for scripts to store/log. */
    public String register() {
        Identifier location = Identifier.fromNamespaceAndPath(modId, id);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, location);
        properties = properties.setId(key);

        Item item = new Item(properties);
        Registry.register(BuiltInRegistries.ITEM, key, item);

        return location.toString();
    }
}
