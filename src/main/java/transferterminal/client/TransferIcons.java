package transferterminal.client;

import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import transferterminal.TransferTerminalMod;

/** The three layers of the terminal's screen face, drawn in the cable's colours like every AE2 terminal. */
@SideOnly(Side.CLIENT)
public final class TransferIcons {

    public static IIcon frontBright;
    public static IIcon frontColored;
    public static IIcon frontDark;

    @SubscribeEvent
    public void onTextureStitch(final TextureStitchEvent.Pre event) {
        // 0 is the block texture sheet, the one parts are drawn from.
        if (event.map.getTextureType() == 0) {
            frontBright = event.map.registerIcon(TransferTerminalMod.MODID + ":transfer_terminal_bright");
            frontColored = event.map.registerIcon(TransferTerminalMod.MODID + ":transfer_terminal_colored");
            frontDark = event.map.registerIcon(TransferTerminalMod.MODID + ":transfer_terminal_dark");
        }
    }
}
