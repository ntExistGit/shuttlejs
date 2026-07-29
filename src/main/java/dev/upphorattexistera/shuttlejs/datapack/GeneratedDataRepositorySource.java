package dev.upphorattexistera.shuttlejs.datapack;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * ALSO HIGH UNCERTAINTY: Pack.readMetaAndCreate's exact parameter types
 * (the resources-supplier functional interface name, PackLocationInfo's
 * constructor args, PackSelectionConfig's constructor args) have all
 * shifted across 1.20.5 -> 1.21.x. Written against my best understanding;
 * check against whatever your IDE resolves for these classes under
 * 26.1.2's Pack/PackLocationInfo/PackSelectionConfig.
 *
 * Registered into PackRepository by PackRepositoryMixin, always enabled,
 * top priority (so its recipes can override vanilla ones if a script ever
 * needs to).
 */
public final class GeneratedDataRepositorySource implements RepositorySource {

    @Override
    public void loadPacks(Consumer<Pack> profileAdder) {
        System.out.println("[ShuttleJS] GeneratedDataRepositorySource.loadPacks() called");

        PackLocationInfo location = new PackLocationInfo(
                "shuttlejs_generated",
                Component.literal("ShuttleJS Generated Content"),
                PackSource.BUILT_IN,
                Optional.empty()
        );

        try {
            Pack pack = Pack.readMetaAndCreate(
                    location,
                    new Pack.ResourcesSupplier() {
                        @Override
                        public PackResources openPrimary(PackLocationInfo location) {
                            return GeneratedDataPackResources.INSTANCE;
                        }

                        @Override
                        public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                            return GeneratedDataPackResources.INSTANCE;
                        }
                    },
                    PackType.SERVER_DATA,
                    new PackSelectionConfig(true, Pack.Position.TOP, false)
            );

            System.out.println("[ShuttleJS] readMetaAndCreate returned: " + pack);

            if (pack != null) {
                profileAdder.accept(pack);
                System.out.println("[ShuttleJS] pack accepted into repository");
            }
        } catch (Throwable t) {
            System.out.println("[ShuttleJS] loadPacks() threw:");
            t.printStackTrace();
        }
    }
}