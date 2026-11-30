package transferterminal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import transferterminal.compat.AE2Compat;
import transferterminal.compat.OfficialTerminalCheck;

@Mod(
    modid = TransferTerminalMod.MODID,
    name = TransferTerminalMod.NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:appliedenergistics2@[rv3-beta-1104-GTNH,);after:gregtech;after:ae2fc")
public class TransferTerminalMod {

    public static final String MODID = "transferterminal";
    public static final String NAME = "ME Transfer Terminal";
    public static final Logger LOG = LogManager.getLogger(NAME);

    /** Start the game with {@code -Dtransferterminal.debug=true} for extra lines in the log. */
    public static final boolean DEBUG = Boolean.getBoolean("transferterminal.debug");

    @Mod.Instance(MODID)
    public static TransferTerminalMod instance;

    @SidedProxy(clientSide = "transferterminal.ClientProxy", serverSide = "transferterminal.CommonProxy")
    public static CommonProxy proxy;

    /** Whether the installed AE2 has a Transfer Terminal of its own, in which case this mod adds nothing at all. */
    private static boolean disabled;

    public static boolean isDisabled() {
        return disabled;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        disabled = OfficialTerminalCheck.isPresent();
        if (disabled) {
            LOG.info("Applied Energistics 2 has a Transfer Terminal of its own, so this mod adds nothing.");
            return;
        }
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (disabled) return;
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (disabled) return;
        proxy.postInit(event);
        if (DEBUG) {
            LOG.info("Simulated inserts are recorded: {}", AE2Compat.describeTracing());
        }
    }
}
