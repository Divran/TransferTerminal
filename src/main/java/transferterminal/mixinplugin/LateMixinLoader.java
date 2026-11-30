package transferterminal.mixinplugin;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

/** Hands the trace mixins to the mixin loader once the mods' jars are known. */
@LateMixin
public final class LateMixinLoader implements ILateMixinLoader {

    /** Same file as {@code OfficialTerminalCheck} looks for, which cannot be used here as it names classes of AE2. */
    private static final String OFFICIAL_PART_CLASS_FILE = "appeng/parts/reporting/PartTransferTerminal.class";

    @Override
    public String getMixinConfig() {
        return "mixins.transferterminal.late.json";
    }

    @Override
    public List<String> getMixins(final Set<String> loadedMods) {
        final ClassLoader loader = LateMixinLoader.class.getClassLoader();
        if (loader != null && loader.getResource(OFFICIAL_PART_CLASS_FILE) != null) {
            // AE2 has its own Transfer Terminal, so this mod stays out of it entirely.
            return Collections.emptyList();
        }
        return Arrays.asList("late.MixinNetworkInventoryHandler", "late.MixinCraftingGridCache");
    }
}
