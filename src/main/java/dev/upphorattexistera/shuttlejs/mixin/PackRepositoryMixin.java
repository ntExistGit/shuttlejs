package dev.upphorattexistera.shuttlejs.mixin;

import dev.upphorattexistera.shuttlejs.datapack.GeneratedDataRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Arrays;

/**
 * Lower risk than it looks: PackRepository(RepositorySource... sources) is
 * a foundational, long-stable constructor shape in Mojang mappings — this
 * targets the constructor's parameter array directly, not any internal
 * field name, so it doesn't depend on guessing private field names the
 * way a field-accessor mixin would.
 */
@Mixin(PackRepository.class)
public class PackRepositoryMixin {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static RepositorySource[] shuttlejs$appendGeneratedSource(RepositorySource[] sources) {
        RepositorySource[] extended = Arrays.copyOf(sources, sources.length + 1);
        extended[sources.length] = new GeneratedDataRepositorySource();
        return extended;
    }
}