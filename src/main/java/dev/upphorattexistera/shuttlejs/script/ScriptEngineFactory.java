package dev.upphorattexistera.shuttlejs.script;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.ClassShutter;
import org.mozilla.javascript.ScriptableObject;

/**
 * Owns Rhino Context creation and scope setup. Kept separate from
 * ScriptLoader so the sandboxing policy lives in exactly one place.
 *
 * NOTE: class/method names for the Minecraft-side bindings elsewhere in
 * this skeleton are written against the *expected* 26.1.2 official
 * mappings (Player, ItemStack, etc). Since this environment can't
 * compile against the real Minecraft jar, double check every MC import
 * against what your IDE actually resolves — treat those as best-effort
 * placeholders, not verified signatures.
 */
public final class ScriptEngineFactory {

    private static final ContextFactory FACTORY = new ContextFactory() {
        @Override
        protected boolean hasFeature(Context cx, int featureIndex) {
            // Interpreted mode only — no bytecode-compiled JS classes.
            // Simpler classloading story inside a mod jar, and we don't
            // need the perf of compiled mode for event-callback style scripts.
            if (featureIndex == Context.FEATURE_ENABLE_JAVA_MAP_ACCESS) {
                return true;
            }
            return super.hasFeature(cx, featureIndex);
        }
    };

    private ScriptEngineFactory() {}

    /** Enter a sandboxed Rhino context. Must be paired with Context.exit() in a finally block. */
    public static Context enterContext() {
        Context cx = FACTORY.enterContext();
        cx.setOptimizationLevel(-1); // interpreted mode, see above
        cx.setLanguageVersion(Context.VERSION_ES6);
        cx.setClassShutter(shutter());
        return cx;
    }

    /** Fresh global scope with the `Events` and `console` host objects bound in,
     *  plus any phase-specific extras (e.g. `Registry` during STARTUP only). */
    public static ScriptableObject newGlobalScope(Context cx, Object eventBus, java.util.Map<String, Object> extraBindings) {
        ImporterTopLevel scope = new ImporterTopLevel(cx);
        ScriptableObject.putProperty(scope, "Events", Context.javaToJS(eventBus, scope));
        ScriptableObject.putProperty(scope, "console", Context.javaToJS(new ConsoleBinding(), scope));
        for (var entry : extraBindings.entrySet()) {
            ScriptableObject.putProperty(scope, entry.getKey(), Context.javaToJS(entry.getValue(), scope));
        }
        return scope;
    }

    /**
     * Blocks the obvious footguns: raw reflection, process/file access outside
     * what our own wrapper classes expose. This is a starting list, not a
     * complete security boundary — treat script authors as semi-trusted
     * (modpack makers), not as untrusted internet input.
     */
    private static ClassShutter shutter() {
        return fullClassName -> {
            if (fullClassName.startsWith("java.lang.reflect.")) return false;
            if (fullClassName.equals("java.lang.Runtime")) return false;
            if (fullClassName.equals("java.lang.ProcessBuilder")) return false;
            if (fullClassName.startsWith("java.io.File")) return false;
            if (fullClassName.startsWith("java.nio.file.")) return false;
            return true;
        };
    }

    /** Minimal console.log/warn/error surface for scripts. */
    public static final class ConsoleBinding {
        public void log(Object msg) { System.out.println("[ShuttleJS] " + msg); }
        public void warn(Object msg) { System.out.println("[ShuttleJS/WARN] " + msg); }
        public void error(Object msg) { System.out.println("[ShuttleJS/ERROR] " + msg); }
    }
}
