package transferterminal.network;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import transferterminal.TransferTerminalMod;

/** The mod's own network channel. AE2's channel only carries the packets AE2 itself lists. */
public final class TransferNetwork {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE
        .newSimpleChannel(TransferTerminalMod.MODID);

    private TransferNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(MessageTransferRows.Handler.class, MessageTransferRows.class, 0, Side.CLIENT);
    }

    public static void sendTo(final MessageTransferRows message, final EntityPlayerMP player) {
        CHANNEL.sendTo(message, player);
    }
}
