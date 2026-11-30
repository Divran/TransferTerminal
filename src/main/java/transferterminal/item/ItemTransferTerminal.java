package transferterminal.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import appeng.api.AEApi;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.core.CreativeTab;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import transferterminal.TransferTerminalMod;
import transferterminal.lang.TransferTips;
import transferterminal.part.PartTransferTerminal;

/** The ME Transfer Terminal as an item, placed on cables like any other terminal. */
public final class ItemTransferTerminal extends Item implements IPartItem {

    public static final String NAME = "transfer_terminal";

    public ItemTransferTerminal() {
        this.setUnlocalizedName(TransferTerminalMod.MODID + "." + NAME);
        this.setCreativeTab(CreativeTab.instance);
        AEApi.instance()
            .partHelper()
            .setItemBusRenderer(this);
    }

    @Override
    public IPart createPartFromItemStack(final ItemStack is) {
        return new PartTransferTerminal(is);
    }

    @Override
    public boolean onItemUse(final ItemStack is, final EntityPlayer player, final World world, final int x, final int y,
        final int z, final int side, final float hitX, final float hitY, final float hitZ) {
        return AEApi.instance()
            .partHelper()
            .placeBus(is, x, y, z, side, player, world);
    }

    /** Parts are drawn from the block texture sheet. */
    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(final IIconRegister register) {
        this.itemIcon = register.registerIcon(TransferTerminalMod.MODID + ":" + NAME);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(final ItemStack is, final EntityPlayer player, final List lines,
        final boolean advanced) {
        for (final String line : TransferTips.TransferTerminal.getLocal()
            .split("\\\\n")) {
            lines.add(line);
        }
    }
}
