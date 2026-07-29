package dev.upphorattexistera.shuttlejs.client;

import dev.upphorattexistera.shuttlejs.ShuttleJS;
import dev.upphorattexistera.shuttlejs.script.ScriptLoader;
import dev.upphorattexistera.shuttlejs.script.ScriptPhase;

import net.fabricmc.api.ClientModInitializer;

public final class ShuttleJSClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Uses the same EVENTS bus as the common side, so a client_scripts
        // file can do Events.on("item_tooltip", ...) and a server_scripts
        // file can do Events.on("item_right_click", ...) without either
        // side needing to know the other exists. Just make sure nothing
        // in client_scripts ever gets dispatched from common code and
        // vice versa — that's what would reintroduce the client-on-server
        // crash this source-set split exists to prevent.
        new ScriptLoader().runPhase(ScriptPhase.CLIENT, ShuttleJS.EVENTS, java.util.Map.of());
    }
}
