package transferterminal;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import transferterminal.api.ITransferTerminal;
import transferterminal.api.TransferComponentInfo;
import transferterminal.client.GuiTransferTerminal;
import transferterminal.client.TransferIcons;

/** Client-only setup: rendering and the screen. */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new TransferIcons());
    }

    @Override
    public String getServerLanguage() {
        return Minecraft.getMinecraft()
            .getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode();
    }

    @Override
    public Object createTerminalScreen(final InventoryPlayer inventory, final ITransferTerminal terminal) {
        return new GuiTransferTerminal(inventory, terminal);
    }

    @Override
    public void receiveRows(final List<TransferComponentInfo> rows, final int total, final int start,
        final boolean first, final boolean last) {
        if (Minecraft.getMinecraft().currentScreen instanceof GuiTransferTerminal gui) {
            gui.receiveRows(rows, total, start, first, last);
        }
    }
}
