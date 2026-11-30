package transferterminal.part;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.networking.events.MENetworkBootingStatusChange;
import appeng.api.networking.events.MENetworkCellArrayUpdate;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.parts.IPartRenderHelper;
import appeng.api.storage.StorageName;
import appeng.client.texture.CableBusTextures;
import appeng.helpers.IPrimaryGuiIconProvider;
import appeng.parts.reporting.AbstractPartDisplay;
import appeng.tile.inventory.IAEStackInventory;
import appeng.tile.inventory.IIAEStackInventory;
import appeng.util.Platform;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import transferterminal.api.ITransferTerminal;
import transferterminal.api.TransferSettings;
import transferterminal.client.TransferIcons;
import transferterminal.network.TransferGuiHandler;

public class PartTransferTerminal extends AbstractPartDisplay
    implements ITransferTerminal, IPrimaryGuiIconProvider, IIAEStackInventory {

    private static final String QUERY_TAG = "transferQuery";
    private static final String SEARCH_TAG = "transferSearch";
    private static final String TYPES_TAG = "transferTypes";

    /** Longest search text the terminal keeps. */
    public static final int MAX_SEARCH_LENGTH = 256;

    private final TransferSettings settings = new TransferSettings(this::save);
    private final IAEStackInventory query = new IAEStackInventory(this, 1);
    private String searchText = "";
    private long changeCount;
    private final Map<String, Boolean> typeOverrides = new HashMap<>();
    private long typeOverridesRevision;

    public PartTransferTerminal(final ItemStack is) {
        super(is);
    }

    @Override
    public boolean onPartActivate(final EntityPlayer player, final Vec3 pos) {
        if (super.onPartActivate(player, pos) || player.isSneaking()) {
            return false;
        }
        if (Platform.isServer()) {
            TransferGuiHandler.open(player, this);
        }
        return true;
    }

    @Override
    public void readFromNBT(final NBTTagCompound data) {
        super.readFromNBT(data);
        this.settings.readFromNBT(data);
        this.query.readFromNBT(data, QUERY_TAG);
        this.searchText = data.getString(SEARCH_TAG);

        this.typeOverrides.clear();
        final NBTTagCompound types = data.getCompoundTag(TYPES_TAG);
        for (final Object key : types.func_150296_c()) {
            this.typeOverrides.put((String) key, types.getBoolean((String) key));
        }
        this.typeOverridesRevision++;
    }

    @Override
    public void writeToNBT(final NBTTagCompound data) {
        super.writeToNBT(data);
        this.settings.writeToNBT(data);
        this.query.writeToNBT(data, QUERY_TAG);
        if (this.searchText.isEmpty()) {
            data.removeTag(SEARCH_TAG);
        } else {
            data.setString(SEARCH_TAG, this.searchText);
        }

        if (this.typeOverrides.isEmpty()) {
            data.removeTag(TYPES_TAG);
        } else {
            final NBTTagCompound types = new NBTTagCompound();
            for (final Map.Entry<String, Boolean> entry : this.typeOverrides.entrySet()) {
                types.setBoolean(entry.getKey(), entry.getValue());
            }
            data.setTag(TYPES_TAG, types);
        }
    }

    @Override
    public TransferSettings getSettings() {
        return this.settings;
    }

    /**
     * A setting can change before the part has a host, which is when there is nothing to save yet.
     */
    private void save() {
        if (this.getHost() != null) {
            this.saveChanges();
        }
    }

    @Override
    public IAEStackInventory getQueryInventory() {
        return this.query;
    }

    @Override
    public void saveAEStackInv() {
        this.save();
    }

    @Override
    public IAEStackInventory getAEInventoryByName(final StorageName name) {
        return this.query;
    }

    @Override
    public String getSearchText() {
        return this.searchText;
    }

    @Override
    public void setSearchText(final String text) {
        // The text comes from the client and is saved with the part, so its length is capped.
        String value = text == null ? "" : text;
        if (value.length() > MAX_SEARCH_LENGTH) {
            value = value.substring(0, MAX_SEARCH_LENGTH);
        }
        if (!value.equals(this.searchText)) {
            this.searchText = value;
            this.save();
        }
    }

    @Override
    public Map<String, Boolean> getTypeOverrides() {
        return Collections.unmodifiableMap(this.typeOverrides);
    }

    @Override
    public void setTypeShown(final String key, final boolean shown) {
        if (key != null && !Boolean.valueOf(shown)
            .equals(this.typeOverrides.put(key, shown))) {
            this.typeOverridesRevision++;
            this.save();
        }
    }

    @Override
    public void resetTypeOverrides() {
        if (!this.typeOverrides.isEmpty()) {
            this.typeOverrides.clear();
            this.typeOverridesRevision++;
            this.save();
        }
    }

    @Override
    public long getTypeOverridesRevision() {
        return this.typeOverridesRevision;
    }

    /**
     * AE2 only knows the textures of its own terminals, so the three below are never drawn: the two render methods
     * are replaced with copies that draw this terminal's own face instead.
     */
    @Override
    public CableBusTextures getFrontBright() {
        return CableBusTextures.PartTerminal_Bright;
    }

    @Override
    public CableBusTextures getFrontColored() {
        return CableBusTextures.PartTerminal_Colored;
    }

    @Override
    public CableBusTextures getFrontDark() {
        return CableBusTextures.PartTerminal_Dark;
    }

    /** {@link AbstractPartDisplay#renderInventory} with this terminal's face. */
    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventory(final IPartRenderHelper rh, final RenderBlocks renderer) {
        rh.setBounds(2, 2, 14, 14, 14, 16);

        final IIcon sideTexture = CableBusTextures.PartMonitorSides.getIcon();
        final IIcon backTexture = CableBusTextures.PartMonitorBack.getIcon();

        rh.setTexture(
            sideTexture,
            sideTexture,
            backTexture,
            this.getItemStack()
                .getIconIndex(),
            sideTexture,
            sideTexture);
        rh.renderInventoryBox(renderer);

        rh.setInvColor(this.getColor().whiteVariant);
        rh.renderInventoryFace(TransferIcons.frontBright, ForgeDirection.SOUTH, renderer);

        rh.setInvColor(this.getColor().mediumVariant);
        rh.renderInventoryFace(TransferIcons.frontDark, ForgeDirection.SOUTH, renderer);

        rh.setInvColor(this.getColor().blackVariant);
        rh.renderInventoryFace(TransferIcons.frontColored, ForgeDirection.SOUTH, renderer);

        rh.setBounds(4, 4, 13, 12, 12, 14);
        rh.renderInventoryBox(renderer);
    }

    /** {@link AbstractPartDisplay#renderStatic} with this terminal's face. */
    @Override
    @SideOnly(Side.CLIENT)
    public void renderStatic(final int x, final int y, final int z, final IPartRenderHelper rh,
        final RenderBlocks renderer) {
        this.setRenderCache(rh.useSimplifiedRendering(x, y, z, this, this.getRenderCache()));

        final IIcon sideTexture = CableBusTextures.PartMonitorSides.getIcon();
        final IIcon backTexture = CableBusTextures.PartMonitorBack.getIcon();

        rh.setTexture(
            sideTexture,
            sideTexture,
            backTexture,
            this.getItemStack()
                .getIconIndex(),
            sideTexture,
            sideTexture);

        rh.setBounds(2, 2, 14, 14, 14, 16);
        rh.renderBlock(x, y, z, renderer);

        final Tessellator tess = Tessellator.instance;
        if (this.getLightLevel() > 0) {
            final int l = 13;
            tess.setBrightness(l << 20 | l << 4);
        }

        final int spin = this.getSpin();
        renderer.uvRotateBottom = spin;
        renderer.uvRotateEast = spin;
        renderer.uvRotateNorth = spin;
        renderer.uvRotateSouth = spin;
        renderer.uvRotateTop = spin;
        renderer.uvRotateWest = spin;

        tess.setColorOpaque_I(this.getColor().whiteVariant);
        rh.renderFace(x, y, z, TransferIcons.frontBright, ForgeDirection.SOUTH, renderer);

        tess.setColorOpaque_I(this.getColor().mediumVariant);
        rh.renderFace(x, y, z, TransferIcons.frontDark, ForgeDirection.SOUTH, renderer);

        tess.setColorOpaque_I(this.getColor().blackVariant);
        rh.renderFace(x, y, z, TransferIcons.frontColored, ForgeDirection.SOUTH, renderer);

        renderer.uvRotateBottom = 0;
        renderer.uvRotateEast = 0;
        renderer.uvRotateNorth = 0;
        renderer.uvRotateSouth = 0;
        renderer.uvRotateTop = 0;
        renderer.uvRotateWest = 0;

        final IIcon sideStatusTexture = CableBusTextures.PartMonitorSidesStatus.getIcon();

        rh.setTexture(
            sideStatusTexture,
            sideStatusTexture,
            backTexture,
            this.getItemStack()
                .getIconIndex(),
            sideStatusTexture,
            sideStatusTexture);

        rh.setBounds(4, 4, 13, 12, 12, 14);
        rh.renderBlock(x, y, z, renderer);

        final boolean hasChan = (this.getClientFlags() & (POWERED_FLAG | CHANNEL_FLAG))
            == (POWERED_FLAG | CHANNEL_FLAG);
        final boolean hasPower = (this.getClientFlags() & POWERED_FLAG) == POWERED_FLAG;

        if (hasChan) {
            final int l = 14;
            tess.setBrightness(l << 20 | l << 4);
            tess.setColorOpaque_I(this.getColor().blackVariant);
        } else if (hasPower) {
            final int l = 9;
            tess.setBrightness(l << 20 | l << 4);
            tess.setColorOpaque_I(this.getColor().whiteVariant);
        } else {
            tess.setBrightness(0);
            tess.setColorOpaque_I(0x000000);
        }

        final IIcon sideStatusLightTexture = CableBusTextures.PartMonitorSidesStatusLights.getIcon();

        rh.renderFace(x, y, z, sideStatusLightTexture, ForgeDirection.EAST, renderer);
        rh.renderFace(x, y, z, sideStatusLightTexture, ForgeDirection.WEST, renderer);
        rh.renderFace(x, y, z, sideStatusLightTexture, ForgeDirection.UP, renderer);
        rh.renderFace(x, y, z, sideStatusLightTexture, ForgeDirection.DOWN, renderer);
    }

    @Override
    public long getChangeCount() {
        return this.changeCount;
    }

    @MENetworkEventSubscribe
    public void onNetworkBootingChanged(final MENetworkBootingStatusChange event) {
        if (!event.isBooting) {
            this.changeCount++;
        }
    }

    @MENetworkEventSubscribe
    public void onCellArrayChanged(final MENetworkCellArrayUpdate event) {
        this.changeCount++;
    }

    @Override
    public ItemStack getPrimaryGuiIcon() {
        return this.getItemStack()
            .copy();
    }
}
