package dev.upphorattexistera.shuttlejs.wrapper;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

import java.util.Optional;

/**
 * Deliberately NOT exposing net.minecraft.world.entity.player.Player
 * directly to scripts. Rhino resolves overloads reflectively and picks
 * whichever public method matches by shape, which is a mess against a
 * class as large as Player. A thin wrapper with plain, JS-friendly
 * method names is what KubeJS does too, for the same reason.
 *
 * NOTE: package paths (net.minecraft.world.effect.*, etc.) are my best
 * guess at where these classes live under 26.1.2's official mappings —
 * verify against what your IDE actually resolves before compiling.
 */
public final class JSPlayer {

    private final Player handle;

    public JSPlayer(Player handle) {
        this.handle = handle;
    }

    /** Escape hatch for advanced scripts that need the real object. */
    public Player raw() {
        return handle;
    }

    public boolean isSneaking() {
        return handle.isShiftKeyDown();
    }

    public String getName() {
        return handle.getName().getString();
    }

    public void sendMessage(String message) {
        handle.sendSystemMessage(Component.literal(message));
    }

    /** effectId like "minecraft:speed". durationTicks, amplifier (0 = level I). */
    public void addEffect(String effectId, int durationTicks, int amplifier) {
        Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(effectId));
        if (effect.isEmpty()) {
            System.err.println("[ShuttleJS] Unknown mob effect: " + effectId);
            return;
        }
        handle.addEffect(new MobEffectInstance(effect.get(), durationTicks, amplifier));
    }

    public JSItemStack getMainHandItem() {
        return new JSItemStack(handle.getMainHandItem());
    }
}
