package transferterminal.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.parts.IPart;
import appeng.container.PrimaryGui;
import appeng.util.Platform;
import transferterminal.network.TransferGuiHandler;
import transferterminal.part.PartTransferTerminal;

/**
 * The way back to the Transfer Terminal from a screen opened over it, such as AE2's dialog for typing an amount. AE2
 * can only return to screens from its own list, so the terminal is reopened here instead.
 */
public final class TransferPrimaryGui extends PrimaryGui {

    public TransferPrimaryGui(final ItemStack icon, final TileEntity tile, final ForgeDirection side) {
        super(null, icon, tile, side);
    }

    @Override
    public void open(final EntityPlayer player) {
        if (Platform.isClient()) {
            return;
        }
        final IPart part = Platform.getPartFromTE(this.te, this.side);
        if (part instanceof PartTransferTerminal terminal) {
            TransferGuiHandler.open(player, terminal);
        }
    }
}
