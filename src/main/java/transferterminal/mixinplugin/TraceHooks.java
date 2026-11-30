package transferterminal.mixinplugin;

/**
 * Names of the places in Applied Energistics 2 where a simulated insert is recorded. Loads no class of AE2 or
 * Minecraft, as the mixin plugin uses it before those exist.
 */
public final class TraceHooks {

    public static final String CRAFTING_CLASS = "appeng.me.cache.CraftingGridCache";

    public static final String INJECT_ITEMS = "injectItems(Lappeng/api/storage/data/IAEStack;"
        + "Lappeng/api/config/Actionable;Lappeng/api/networking/security/BaseActionSource;)"
        + "Lappeng/api/storage/data/IAEStack;";

    /** A network handing the stack to one of its storage handlers. */
    public static final String HAND_OVER = "Lappeng/api/storage/IMEInventoryHandler;" + INJECT_ITEMS;

    /** A network handing the stack to a crafting CPU that waits for it. */
    public static final String CPU_HAND_OVER = "Lappeng/me/cluster/implementations/CraftingCPUCluster;" + INJECT_ITEMS;

    public static final String TEST_PERMISSION = "Lappeng/me/storage/NetworkInventoryHandler;"
        + "testPermission(Lappeng/api/networking/security/BaseActionSource;"
        + "Lappeng/api/config/SecurityPermissions;)Z";

    /** Name of the method handling the hook for crafting CPUs. */
    static final String CRAFTING_HOOK = "transferterminal$traceCpu";

    private static volatile boolean craftingTraced;

    private TraceHooks() {}

    static void craftingTraced(final boolean traced) {
        craftingTraced = traced;
    }

    /**
     * Only meaningful once AE2's crafting cache class is loaded.
     *
     * @return whether crafting CPUs taking part of a simulated insert are recorded
     */
    public static boolean isCraftingTraced() {
        return craftingTraced;
    }
}
