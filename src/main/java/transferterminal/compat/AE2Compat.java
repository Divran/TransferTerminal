package transferterminal.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.LinkedList;
import java.util.function.Supplier;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.core.AEConfig;
import appeng.core.CommonHelper;
import appeng.me.cache.CraftingGridCache;
import appeng.me.storage.NetworkInventoryHandler;
import transferterminal.TransferTerminalMod;
import transferterminal.inspect.TransferGridLinks;
import transferterminal.mixinplugin.TraceHooks;
import transferterminal.trace.TraceSelfTest;

/**
 * The Transfer Terminal needs a few functions that Applied Energistics 2 only has once the terminal's changes are
 * merged into it. Each one is looked up by its signature once; if the installed AE2 has it, it is called, otherwise
 * this mod's own copy runs.
 */
public final class AE2Compat {

    private static final Method NATIVE_GRID_LINKS = SignatureCheck
        .publicMethod(IGrid.class, "getAllRecursiveGridConnections", Class.class, boolean.class);
    private static final Method NATIVE_GUARD = SignatureCheck
        .publicMethod(NetworkInventoryHandler.class, "guardSimulation", Supplier.class);
    private static final Method NATIVE_SERVER_LANGUAGE = SignatureCheck
        .publicMethod(CommonHelper.class, "getServerLanguage");

    /** Only used when {@link #NATIVE_GUARD} is missing. */
    private static final Field DEPTH_SIM = NATIVE_GUARD != null ? null
        : SignatureCheck.anyField(NetworkInventoryHandler.class, "DEPTH_SIM");

    private AE2Compat() {}

    /**
     * @return {@code own} and every grid linked to it by a storage bus pointing at an interface, in either direction
     */
    @SuppressWarnings("unchecked")
    public static Collection<? extends IGrid> linkedGrids(final IGrid own,
        final Class<? extends IGridHost> accessType) {
        if (NATIVE_GRID_LINKS != null) {
            return (Collection<? extends IGrid>) SignatureCheck.call(NATIVE_GRID_LINKS, own, accessType, true);
        }
        return TransferGridLinks
            .collect(own, grid -> TransferGridLinks.linkedGrids(grid, accessType), AEConfig.instance.maxRecursiveDepth);
    }

    /**
     * Runs simulated storage calls whose exceptions the caller catches. Networks only leave the recursion guard on
     * their way out of a call that returns, so after an exception they would stay on it and refuse every later
     * simulation on this thread. Here the guard is put back as it was however the calls end.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <R> R guardSimulation(final Supplier<R> body) {
        if (NATIVE_GUARD != null) {
            return (R) SignatureCheck.call(NATIVE_GUARD, null, body);
        }

        final LinkedList depth = simulationDepth();
        if (depth == null) {
            return body.get();
        }
        final int size = depth.size();
        try {
            return body.get();
        } finally {
            while (depth.size() > size) {
                depth.pop();
            }
        }
    }

    /**
     * @return AE2's list of networks a simulation is inside of on this thread, null if this AE2 keeps it elsewhere
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static LinkedList simulationDepth() {
        if (DEPTH_SIM == null) {
            return null;
        }
        try {
            final ThreadLocal<LinkedList> holder = (ThreadLocal<LinkedList>) DEPTH_SIM.get(null);
            LinkedList depth = holder.get();
            if (depth == null) {
                // AE2 uses whatever list it finds here, so it is created the way AE2 would.
                holder.set(depth = new LinkedList());
            }
            return depth;
        } catch (final IllegalAccessException | RuntimeException e) {
            return null;
        }
    }

    /**
     * @return the language names are written in on this side: the client's own, or English on a dedicated server
     */
    public static String serverLanguage() {
        if (NATIVE_SERVER_LANGUAGE != null) {
            return (String) SignatureCheck.call(NATIVE_SERVER_LANGUAGE, CommonHelper.proxy);
        }
        return TransferTerminalMod.proxy.getServerLanguage();
    }

    /**
     * Recording a simulated insert needs hooks inside AE2's storage routing. They are left out rather than crashing
     * the game if the installed AE2 routes differently from the one this mod was written for.
     *
     * @return whether a simulated insert reports where the stack went, which Simulate Insertion depends on
     */
    public static boolean isTracingAvailable() {
        // The crafting hook is placed while its class loads, so that has to be loaded before asking.
        return TraceSelfTest.passes() && CraftingGridCache.class != null && TraceHooks.isCraftingTraced();
    }

    /**
     * @return which of the two parts {@link #isTracingAvailable} depends on work, for the debug log
     */
    public static String describeTracing() {
        final boolean available = isTracingAvailable();
        return available + " (storage " + TraceSelfTest.passes() + ", crafting " + TraceHooks.isCraftingTraced() + ")";
    }
}
