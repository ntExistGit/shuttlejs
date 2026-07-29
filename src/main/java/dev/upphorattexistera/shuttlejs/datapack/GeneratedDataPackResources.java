package dev.upphorattexistera.shuttlejs.datapack;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class GeneratedDataPackResources extends AbstractPackResources {

    private static final PackLocationInfo LOCATION = new PackLocationInfo(
            "shuttlejs_generated",
            Component.literal("ShuttleJS Generated Content"),
            PackSource.BUILT_IN,
            Optional.empty()
    );

    private static final byte[] PACK_MCMETA = ("{\"pack\":{\"min_format\":101,\"max_format\":101,"
            + "\"description\":\"ShuttleJS generated content\"}}").getBytes(StandardCharsets.UTF_8);

    public static final GeneratedDataPackResources INSTANCE = new GeneratedDataPackResources();

    private final Map<String, byte[]> files = new LinkedHashMap<>();

    private GeneratedDataPackResources() {
        super(LOCATION);
    }

    /** path like "data/shuttlejs/recipe/ruby_sword.json" */
    public synchronized void put(String path, String jsonContent) {
        files.put(path, jsonContent.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length == 1 && elements[0].equals("pack.mcmeta")) {
            return () -> new ByteArrayInputStream(PACK_MCMETA);
        }
        return null;
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType packType, Identifier location) {
        if (packType != PackType.SERVER_DATA) return null;
        String path = "data/" + location.getNamespace() + "/" + location.getPath();
        byte[] bytes = files.get(path);
        if (bytes == null) return null;
        return () -> new ByteArrayInputStream(bytes);
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType != PackType.SERVER_DATA) return;
        String prefix = "data/" + namespace + "/" + path;
        for (Map.Entry<String, byte[]> entry : files.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) continue;
            String relativePath = entry.getKey().substring(("data/" + namespace + "/").length());
            Identifier id = Identifier.fromNamespaceAndPath(namespace, relativePath);
            byte[] bytes = entry.getValue();
            resourceOutput.accept(id, () -> new ByteArrayInputStream(bytes));
        }
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        Set<String> namespaces = new HashSet<>();
        for (String path : files.keySet()) {
            String[] parts = path.split("/", 3);
            if (parts.length >= 2 && parts[0].equals("data")) {
                namespaces.add(parts[1]);
            }
        }
        return namespaces;
    }

    @Override
    public void close() {
        // nothing to release
    }

    @Override
    public String packId() {
        return "shuttlejs_generated";
    }
}