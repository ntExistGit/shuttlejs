package dev.upphorattexistera.shuttlejs.event;

import dev.upphorattexistera.shuttlejs.wrapper.JSItemStack;
import dev.upphorattexistera.shuttlejs.wrapper.JSPlayer;

/**
 * The object passed as `event` to:
 *   Events.on("item_right_click", (event) => { ... });
 *
 * `cancelled` is read back by the Fabric callback after dispatch() returns
 * (see ShuttleJS.onInitialize) to decide whether to return ActionResult.FAIL
 * instead of PASS.
 */
public final class ItemRightClickEvent {

    public final JSPlayer player;
    public final JSItemStack item;
    private boolean cancelled = false;

    public ItemRightClickEvent(JSPlayer player, JSItemStack item) {
        this.player = player;
        this.item = item;
    }

    /** Called from JS: event.cancel() */
    public void cancel() {
        this.cancelled = true;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
