package dev.upphorattexistera.shuttlejs.script;

/**
 * The three loading phases, mirroring the KubeJS convention:
 *
 *  STARTUP  – runs once, before registries freeze. Use for registering
 *             custom items/blocks/creative tabs. Cannot run again on /reload.
 *  SERVER   – runs on server start / datapack reload. Recipes, loot,
 *             gameplay event listeners (right-click, entity death, etc).
 *  CLIENT   – runs on the client only (tooltips, rendering hooks, HUD).
 *             Lives in the `client` source set — never touch this from
 *             common code, and never let it reference server-only classes.
 */
public enum ScriptPhase {
    STARTUP("startup_scripts"),
    SERVER("server_scripts"),
    CLIENT("client_scripts");

    private final String folderName;

    ScriptPhase(String folderName) {
        this.folderName = folderName;
    }

    public String folderName() {
        return folderName;
    }
}
