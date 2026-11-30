package transferterminal.api;

import transferterminal.inspect.CoreTransferInspectors;

/** Entry point for other mods that want their machines listed in the Transfer Terminal. */
public final class TransferTerminalApi {

    private TransferTerminalApi() {}

    /**
     * Register inspectors during or after init.
     *
     * @return the registry of everything the Transfer Terminal can list
     */
    public static ITransferInspectorRegistry inspectors() {
        return Holder.REGISTRY;
    }

    /** Created on first use, as the built-in inspectors name classes of AE2. */
    private static final class Holder {

        private static final ITransferInspectorRegistry REGISTRY = CoreTransferInspectors.createRegistry();
    }
}
