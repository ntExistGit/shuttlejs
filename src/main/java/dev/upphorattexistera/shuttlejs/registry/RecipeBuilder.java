package dev.upphorattexistera.shuttlejs.registry;

import dev.upphorattexistera.shuttlejs.datapack.GeneratedDataPackResources;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JS side:
 *   Recipes.shaped("ruby_sword")
 *       .pattern([" R ", " R ", " S "])
 *       .key("R", "shuttlejs:ruby_shard")
 *       .key("S", "minecraft:stick")
 *       .result("minecraft:diamond_sword", 1)
 *       .register();
 *
 * Unlike ItemBuilder, this never touches a Minecraft registry directly —
 * it writes a plain vanilla shaped-recipe JSON string into the in-memory
 * GeneratedDataPackResources, exactly as if it were a normal datapack file
 * at data/<modid>/recipe/<id>.json. Vanilla's own recipe deserializer does
 * the actual parsing once the game reads our pack — that's the whole
 * point of the virtual-pack approach: we don't reimplement recipe parsing,
 * we hand vanilla data in the shape it already expects.
 *
 * NOTE: the recipe JSON schema below (result as {"id","count"}, key as
 * {"item": "..."}) reflects the post-1.20.5 components-era schema. Worth
 * double-checking against an actual vanilla recipe json (e.g. via
 * /data get or the shipped data/minecraft/recipe/*.json in the game jar)
 * before trusting this blindly — schema is data, not code, so it won't
 * show up as a compile error if wrong, only as a silently-ignored recipe.
 */
public final class RecipeBuilder {

    private final String modId;
    private final String id;
    private final List<String> pattern = new ArrayList<>();
    private final Map<String, String> keys = new LinkedHashMap<>();
    private String resultItem;
    private int resultCount = 1;

    public RecipeBuilder(String modId, String id) {
        this.modId = modId;
        this.id = id;
    }

    public RecipeBuilder pattern(String[] rows) {
        pattern.clear();
        pattern.addAll(Arrays.asList(rows));
        return this;
    }

    public RecipeBuilder key(String symbol, String itemId) {
        keys.put(symbol, itemId);
        return this;
    }

    public RecipeBuilder result(String itemId, int count) {
        this.resultItem = itemId;
        this.resultCount = count;
        return this;
    }

    /** Writes the recipe into the generated pack. Returns "modid:id" for scripts to log/store. */
    public String register() {
        GeneratedDataPackResources.INSTANCE.put(
                "data/" + modId + "/recipe/" + id + ".json",
                toJson()
        );
        return modId + ":" + id;
    }

    // Hand-rolled JSON string building rather than pulling in a JSON
    // library dependency just for this — fine while the shape stays this
    // small; switch to Gson (already on the classpath via Minecraft
    // itself) if this grows past shaped/shapeless.
    private String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"type\":\"minecraft:crafting_shaped\",");
        sb.append("\"pattern\":[");
        for (int i = 0; i < pattern.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"")
                    .append(escape(pattern.get(i)))
                    .append("\"");
        }
        sb.append("],");
        sb.append("\"key\":{");
        int i = 0;
        for (Map.Entry<String, String> entry : keys.entrySet()) {
            if (i++ > 0) sb.append(",");
            sb.append("\"")
                    .append(entry.getKey())
                    .append("\":\"")
                    .append(entry.getValue())
                    .append("\"");
        }
        sb.append("},");
        sb.append("\"result\":{\"id\":\"")
                .append(resultItem)
                .append("\",\"count\":")
                .append(resultCount)
                .append("}");
        sb.append("}");
        return sb.toString();
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}