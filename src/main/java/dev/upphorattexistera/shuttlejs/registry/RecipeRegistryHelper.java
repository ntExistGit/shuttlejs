package dev.upphorattexistera.shuttlejs.registry;

/**
 * Bound as the global `Recipes` object, SERVER phase.
 *
 * JS side:
 *   Recipes.shaped("ruby_sword")...register();
 */
public final class RecipeRegistryHelper {

    private final String modId;

    public RecipeRegistryHelper(String modId) {
        this.modId = modId;
    }

    public RecipeBuilder shaped(String id) {
        return new RecipeBuilder(modId, id);
    }
}