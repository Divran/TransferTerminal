package transferterminal.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import appeng.api.definitions.IParts;
import appeng.items.parts.PartType;

/**
 * Tells whether the installed Applied Energistics 2 already has a Transfer Terminal of its own. If it does, the
 * terminal was added officially and this mod turns itself off completely.
 */
public final class OfficialTerminalCheck {

    /** Where AE2 keeps the part if it has one. Checked as a file so no AE2 class is loaded early. */
    private static final String PART_CLASS_FILE = "appeng/parts/reporting/PartTransferTerminal.class";

    private static Boolean present;

    private OfficialTerminalCheck() {}

    /**
     * Safe before mods are loaded, as it loads no class of AE2.
     *
     * @return whether AE2's jar contains a Transfer Terminal part
     */
    public static boolean isPartClassPresent() {
        final ClassLoader loader = OfficialTerminalCheck.class.getClassLoader();
        return loader != null && loader.getResource(PART_CLASS_FILE) != null;
    }

    /**
     * Only call once AE2 has been constructed.
     *
     * @return whether AE2 has a Transfer Terminal of its own
     */
    public static synchronized boolean isPresent() {
        if (present == null) {
            present = isPartClassPresent() || hasTerminalName(partTypeNames())
                || SignatureCheck.publicMethod(IParts.class, "transferTerminal") != null;
        }
        return present;
    }

    /**
     * @return whether any of the names is that of a transfer terminal, however it is capitalised or separated
     */
    static boolean hasTerminalName(final Collection<String> names) {
        for (final String name : names) {
            final String plain = name.toLowerCase(Locale.ROOT)
                .replace("_", "")
                .replace(" ", "");
            if (plain.contains("transferterminal")) {
                return true;
            }
        }
        return false;
    }

    private static List<String> partTypeNames() {
        final List<String> names = new ArrayList<>();
        try {
            for (final PartType type : PartType.values()) {
                names.add(type.name());
            }
        } catch (final LinkageError e) {
            // An AE2 that moved its part list: the other checks decide.
        }
        return names;
    }
}
