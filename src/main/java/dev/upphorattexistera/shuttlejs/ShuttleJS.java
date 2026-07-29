package dev.upphorattexistera.shuttlejs;

import dev.upphorattexistera.shuttlejs.event.ItemRightClickEvent;
import dev.upphorattexistera.shuttlejs.event.ShuttleEventBus;
import dev.upphorattexistera.shuttlejs.registry.ItemRegistryHelper;
import dev.upphorattexistera.shuttlejs.registry.RecipeRegistryHelper;
import dev.upphorattexistera.shuttlejs.script.ScriptLoader;
import dev.upphorattexistera.shuttlejs.script.ScriptPhase;
import dev.upphorattexistera.shuttlejs.wrapper.JSItemStack;
import dev.upphorattexistera.shuttlejs.wrapper.JSPlayer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

public final class ShuttleJS implements ModInitializer {

    public static final String MOD_ID = "shuttlejs";

    /** Shared across STARTUP and every SERVER re-run so listeners
     *  registered in server_scripts don't need STARTUP to re-run too. */
    public static final ShuttleEventBus EVENTS = new ShuttleEventBus();

    @Override
    public void onInitialize() {
        // 1. STARTUP — registers items/blocks/creative tabs, runs exactly once,
        //    before registries freeze. (Registration API calls themselves
        //    aren't wired up in this skeleton yet — that's the next piece:
        //    a JS-facing `Registry.item(...)` host object, analogous to
        //    Events here, called from startup_scripts.)
        new ScriptLoader().runPhase(ScriptPhase.STARTUP, EVENTS,
                Map.of("Registry", new ItemRegistryHelper(MOD_ID)));

        // 2. SERVER — re-run on every server start / reload so edits to
        //    server_scripts take effect without restarting the whole game.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            EVENTS.clear();
            new ScriptLoader().runPhase(ScriptPhase.SERVER, EVENTS,
                    Map.of("Recipes", new RecipeRegistryHelper(MOD_ID)));

            // Force an immediate reload so recipes registered by scripts above are
            // live from the very first world load, not just after /reload — same
            // logic as ReloadCommand.discoverNewPacks/reloadPacks, minus the
            // CommandSourceStack plumbing we don't have here.
            var packRepository = server.getPackRepository();
            var worldData = server.getWorldData();
            packRepository.reload();

            Collection<String> selected = new ArrayList<>(packRepository.getSelectedIds());
            Collection<String> disabled = worldData.getDataConfiguration().dataPacks().getDisabled();
            for (String pack : packRepository.getAvailableIds()) {
                if (!disabled.contains(pack) && !selected.contains(pack)) {
                    selected.add(pack);
                }
            }

            server.reloadResources(selected);
        });

        // 3. Wire exactly one real Fabric callback so the whole chain
        //    (Fabric event -> EVENTS.dispatch -> JS listener -> cancel())
        //    is provable end to end. More callbacks follow the same shape.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!EVENTS.hasListeners("item_right_click")) {
                return InteractionResult.PASS;
            }

            var stack = player.getItemInHand(hand);
            ItemRightClickEvent event = new ItemRightClickEvent(new JSPlayer(player), new JSItemStack(stack));
            EVENTS.dispatch("item_right_click", event);

            return event.isCancelled()
                    ? InteractionResult.FAIL
                    : InteractionResult.PASS;
        });
    }
}
