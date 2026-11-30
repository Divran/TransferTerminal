package transferterminal.network;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.config.SecurityPermissions;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.ISecurityGrid;
import appeng.api.parts.IPart;
import appeng.api.util.DimensionalCoord;
import appeng.container.ContainerOpenContext;
import appeng.util.Platform;
import cpw.mods.fml.common.network.IGuiHandler;
import transferterminal.TransferTerminalMod;
import transferterminal.container.ContainerTransferTerminal;
import transferterminal.part.PartTransferTerminal;

/**
 * Opens the Transfer Terminal's screen. AE2 opens its own screens from a fixed list this mod cannot add to, so this
 * does what that list does for a terminal: find the part, check the player may use it and tell the container where
 * it was opened.
 */
public final class TransferGuiHandler implements IGuiHandler {

    /**
     * Opens the terminal for a player, if they are allowed to. Server side only.
     */
    public static void open(final EntityPlayer player, final PartTransferTerminal terminal) {
        final TileEntity tile = terminal.getHost()
            .getTile();
        if (!mayOpen(player, tile, terminal)) {
            return;
        }
        player.openGui(
            TransferTerminalMod.instance,
            terminal.getSide()
                .ordinal(),
            tile.getWorldObj(),
            tile.xCoord,
            tile.yCoord,
            tile.zCoord);
    }

    /** The same two checks AE2 makes: the player may edit the block, and may build on the terminal's network. */
    private static boolean mayOpen(final EntityPlayer player, final TileEntity tile,
        final PartTransferTerminal terminal) {
        if (!Platform.hasPermissions(new DimensionalCoord(tile), player)) {
            return false;
        }

        final IGridNode node = terminal.getActionableNode();
        final IGrid grid = node == null ? null : node.getGrid();
        if (grid == null) {
            return false;
        }
        final ISecurityGrid security = grid.getCache(ISecurityGrid.class);
        return security != null && security.hasPermission(player, SecurityPermissions.BUILD);
    }

    @Nullable
    private static PartTransferTerminal terminalAt(final World world, final int x, final int y, final int z,
        final ForgeDirection side) {
        final IPart part = Platform.getPartFromTE(world.getTileEntity(x, y, z), side);
        return part instanceof PartTransferTerminal terminal ? terminal : null;
    }

    @Override
    public Object getServerGuiElement(final int id, final EntityPlayer player, final World world, final int x,
        final int y, final int z) {
        final ForgeDirection side = ForgeDirection.getOrientation(id);
        final PartTransferTerminal terminal = terminalAt(world, x, y, z, side);
        if (terminal == null) {
            return null;
        }

        final ContainerTransferTerminal container = new ContainerTransferTerminal(player.inventory, terminal);
        final ContainerOpenContext context = new ContainerOpenContext(terminal);
        context.setWorld(world);
        context.setX(x);
        context.setY(y);
        context.setZ(z);
        context.setSide(side);
        container.setOpenContext(context);
        return container;
    }

    @Override
    public Object getClientGuiElement(final int id, final EntityPlayer player, final World world, final int x,
        final int y, final int z) {
        final PartTransferTerminal terminal = terminalAt(world, x, y, z, ForgeDirection.getOrientation(id));
        return terminal == null ? null : TransferTerminalMod.proxy.createTerminalScreen(player.inventory, terminal);
    }
}
