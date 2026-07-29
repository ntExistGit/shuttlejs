package dev.upphorattexistera.shuttlejs.registry;

/**
 * Bound as the global `Registry` object, STARTUP phase only.
 *
 * JS side:
 *   Registry.item("ruby").stackSize(16).register();
 *
 * modId is fixed to ShuttleJS's own id for now — every custom item ends
 * up under the `shuttlejs:` namespace. Fine for a first pass; if you
 * later want scripts from different packs/mods to register under their
 * own namespace, this is the class that needs a per-script-file modId
 * instead of one shared constant (ScriptLoader would need to pass the
 * originating file/pack name down to here).
 */
public final class ItemRegistryHelper {

    private final String modId;

    public ItemRegistryHelper(String modId) {
        this.modId = modId;
    }

    public ItemBuilder item(String id) {
        return new ItemBuilder(modId, id);
    }
}
