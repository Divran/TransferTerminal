package transferterminal;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import appeng.api.AEApi;
import appeng.api.definitions.IDefinitions;
import appeng.util.Platform;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import transferterminal.api.ITransferTerminal;
import transferterminal.api.TransferComponentInfo;
import transferterminal.api.TransferTerminalApi;
import transferterminal.integration.AE2FCTransferInspectors;
import transferterminal.integration.GTTransferInspectors;
import transferterminal.item.ItemTransferTerminal;
import transferterminal.network.TransferGuiHandler;
import transferterminal.network.TransferNetwork;

/** Everything that runs on both sides. */
public class CommonProxy {

    private static ItemTransferTerminal terminalItem;

    /**
     * @return the Transfer Terminal's item, null while the mod is turned off
     */
    public static ItemTransferTerminal terminalItem() {
        return terminalItem;
    }

    public void preInit(FMLPreInitializationEvent event) {
        terminalItem = new ItemTransferTerminal();
        GameRegistry.registerItem(terminalItem, ItemTransferTerminal.NAME);

        TransferNetwork.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(TransferTerminalMod.instance, new TransferGuiHandler());
    }

    public void init(FMLInitializationEvent event) {
        // Built here so that other mods find the built-in inspectors in place when they add their own.
        TransferTerminalApi.inspectors();
        this.addRecipe();
    }

    public void postInit(FMLPostInitializationEvent event) {
        // A version of the other mod without one of the classes these name only loses its Transfer Terminal rows.
        if (Platform.isAE2FCLoaded) {
            try {
                AE2FCTransferInspectors.register();
            } catch (final LinkageError ignored) {}
        }
        if (Platform.isGTLoaded) {
            try {
                GTTransferInspectors.register();
            } catch (final LinkageError ignored) {}
        }
    }

    /** An Interface Terminal, a Storage Bus and a Logic Processor make a Transfer Terminal. */
    private void addRecipe() {
        final IDefinitions definitions = AEApi.instance()
            .definitions();
        final ItemStack interfaceTerminal = definitions.parts()
            .interfaceTerminal()
            .maybeStack(1)
            .orNull();
        final ItemStack storageBus = definitions.parts()
            .storageBus()
            .maybeStack(1)
            .orNull();
        final ItemStack logicProcessor = definitions.materials()
            .logicProcessor()
            .maybeStack(1)
            .orNull();
        // Any of them can be turned off in AE2's config, which leaves nothing to craft the terminal from.
        if (interfaceTerminal != null && storageBus != null && logicProcessor != null) {
            GameRegistry.addShapelessRecipe(new ItemStack(terminalItem), interfaceTerminal, storageBus, logicProcessor);
        }
    }

    /**
     * @return the language names are written in on this side: the client's own, or English on a dedicated server
     */
    public String getServerLanguage() {
        return "en_US";
    }

    /**
     * @return the terminal's screen, null on a dedicated server
     */
    public Object createTerminalScreen(final InventoryPlayer inventory, final ITransferTerminal terminal) {
        return null;
    }

    /**
     * Hands rows that arrived from the server to the terminal's screen, if it is the one showing.
     */
    public void receiveRows(final List<TransferComponentInfo> rows, final int total, final int start,
        final boolean first, final boolean last) {}
}
