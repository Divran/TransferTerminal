package transferterminal;

import net.minecraft.client.Minecraft;

/** Client-only setup: rendering and the screen. */
public class ClientProxy extends CommonProxy {

    @Override
    public String getServerLanguage() {
        return Minecraft.getMinecraft()
            .getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode();
    }
}
