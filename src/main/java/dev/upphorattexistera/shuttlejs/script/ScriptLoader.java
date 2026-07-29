package dev.upphorattexistera.shuttlejs.script;

import net.fabricmc.loader.api.FabricLoader;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ScriptableObject;

import java.io.IOException;
import java.io.Reader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Reads config/shuttlejs/<phase>/**.js and runs each file in a shared
 * scope for that phase. One ScriptLoader instance per phase-run — don't
 * reuse across STARTUP vs SERVER, they get separate scopes.
 */
public final class ScriptLoader {

    private final Path scriptsRoot;

    public ScriptLoader() {
        this.scriptsRoot = FabricLoader.getInstance().getConfigDir().resolve("shuttlejs");
    }

    /**
     * Loads and executes every .js file under the given phase's folder,
     * in a deterministic (alphabetical, then directory-recursive) order.
     * Returns the populated scope in case the caller needs to poke at
     * anything post-load (STARTUP does not, SERVER/CLIENT usually don't
     * either since side effects happen via the Events bus).
     */
    public ScriptableObject runPhase(ScriptPhase phase, Object eventBus, java.util.Map<String, Object> extraBindings) {
        Path phaseDir = scriptsRoot.resolve(phase.folderName());
        List<Path> files = discover(phaseDir);

        Context cx = ScriptEngineFactory.enterContext();
        try {
            ScriptableObject scope = ScriptEngineFactory.newGlobalScope(cx, eventBus, extraBindings);
            for (Path file : files) {
                execute(cx, scope, file);
            }
            return scope;
        } finally {
            Context.exit();
        }
    }

    private List<Path> discover(Path phaseDir) {
        if (!Files.isDirectory(phaseDir)) {
            return List.of();
        }
        try (Stream<Path> walk = Files.walk(phaseDir)) {
            return walk.filter(p -> p.toString().endsWith(".js"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            ScriptEngineFactory.ConsoleBinding console = new ScriptEngineFactory.ConsoleBinding();
            console.error("Failed to walk " + phaseDir + ": " + e.getMessage());
            return List.of();
        }
    }

    private void execute(Context cx, ScriptableObject scope, Path file) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            cx.evaluateReader(scope, reader, scriptsRoot.relativize(file).toString(), 1, null);
        } catch (Exception e) {
            // Don't let one broken user script take the whole phase down —
            // log and continue, same UX as KubeJS's console error highlighting.
            System.err.println("[ShuttleJS] Error running " + file + ":");
            e.printStackTrace();
        }
    }
}
