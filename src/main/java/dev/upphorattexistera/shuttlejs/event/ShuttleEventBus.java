package dev.upphorattexistera.shuttlejs.event;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.Scriptable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bound into every script's scope as the global `Events` object.
 *
 * JS side:
 *   Events.on("item_right_click", (event) => { ... });
 *
 * Java side (from a Fabric callback):
 *   eventBus.dispatch("item_right_click", jsEventObject);
 *
 * Deliberately generic (string event names) rather than one Java method
 * per event type — keeps this class from growing forever as more event
 * types get added. Typed convenience wrappers (onItemRightClick, etc.)
 * can be layered in JS itself (a small bootstrap script) or as thin
 * Java sugar later if that ergonomics matters more than keeping this
 * file small.
 */
public final class ShuttleEventBus {

    private final Map<String, List<Function>> listeners = new LinkedHashMap<>();

    /** Called from JS: Events.on("event_name", callback) */
    public void on(String eventName, Function callback) {
        listeners.computeIfAbsent(eventName, k -> new ArrayList<>()).add(callback);
    }

    /** Returns true if any script actually listens for this — lets Java-side
     *  callers skip building an event object (and wrapping MC objects) when
     *  nothing is subscribed. Worth checking before doing any non-trivial
     *  wrapping work in a hot path like item-use or tick callbacks. */
    public boolean hasListeners(String eventName) {
        List<Function> l = listeners.get(eventName);
        return l != null && !l.isEmpty();
    }

    /**
     * Fires all listeners for eventName with the given JS-facing event
     * object as the sole argument. Each callback runs in its own try/catch
     * so one broken listener doesn't stop the others.
     */
    public void dispatch(String eventName, Object jsEventObject) {
        List<Function> callbacks = listeners.get(eventName);
        if (callbacks == null || callbacks.isEmpty()) return;

        Context cx = Context.getCurrentContext();
        boolean enteredHere = false;
        if (cx == null) {
            cx = Context.enter();
            enteredHere = true;
        }
        try {
            for (Function fn : callbacks) {
                try {
                    Scriptable scope = fn.getParentScope();
                    Object jsArg = Context.javaToJS(jsEventObject, scope);
                    fn.call(cx, scope, scope, new Object[]{jsArg});
                } catch (Exception e) {
                    System.err.println("[ShuttleJS] Listener for '" + eventName + "' threw:");
                    e.printStackTrace();
                }
            }
        } finally {
            if (enteredHere) Context.exit();
        }
    }

    /** Clears everything — call between STARTUP/SERVER runs, e.g. on /reload,
     *  so listeners don't accumulate duplicates across reloads. */
    public void clear() {
        listeners.clear();
    }
}
