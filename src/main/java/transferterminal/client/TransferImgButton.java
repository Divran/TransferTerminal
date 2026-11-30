package transferterminal.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.opengl.GL11;

import appeng.api.config.YesNo;
import appeng.client.gui.ScreenColor;
import appeng.client.gui.widgets.GuiImgButton;
import appeng.client.texture.ExtraBlockTextures;
import transferterminal.api.TransferDirection;
import transferterminal.api.TransferSetting;
import transferterminal.lang.TransferTips;

/**
 * A button of the Transfer Terminal's screen. AE2's own button only knows the icons and tooltips of AE2's settings, so
 * this one brings its own, drawn from the same sheet of icons.
 */
public final class TransferImgButton extends GuiImgButton {

    private static final Map<Enum<?>, Map<Enum<?>, Look>> LOOKS = new HashMap<>();

    static {
        look(
            TransferSetting.DIRECTION,
            TransferDirection.IMPORT,
            16 * 9 + 1,
            TransferTips.TransferTermDirection,
            TransferTips.TransferTermImport);
        look(
            TransferSetting.DIRECTION,
            TransferDirection.EXPORT,
            16 * 9,
            TransferTips.TransferTermDirection,
            TransferTips.TransferTermExport);
        look(
            TransferSetting.DIRECTION,
            TransferDirection.BOTH,
            16 * 9 + 2,
            TransferTips.TransferTermDirection,
            TransferTips.TransferTermBoth);
        look(
            TransferSetting.CRAFTING_CARD_ONLY,
            YesNo.YES,
            16 + 3,
            TransferTips.TransferTermCraftingOnly,
            TransferTips.TransferTermCraftingOnlyYes);
        look(
            TransferSetting.CRAFTING_CARD_ONLY,
            YesNo.NO,
            16 + 2,
            TransferTips.TransferTermCraftingOnly,
            TransferTips.TransferTermCraftingOnlyNo);
        look(
            TransferSetting.HIDE_UNFILTERED,
            YesNo.YES,
            16 * 13 + 7,
            TransferTips.TransferTermHideUnfiltered,
            TransferTips.TransferTermHideUnfilteredYes);
        look(
            TransferSetting.HIDE_UNFILTERED,
            YesNo.NO,
            16 * 13 + 6,
            TransferTips.TransferTermHideUnfiltered,
            TransferTips.TransferTermHideUnfilteredNo);
        look(
            TransferSetting.NETWORK_ONLY,
            YesNo.YES,
            8 * 16 + 13,
            TransferTips.TransferTermNetworkOnly,
            TransferTips.TransferTermNetworkOnlyYes);
        look(
            TransferSetting.NETWORK_ONLY,
            YesNo.NO,
            8 * 16 + 12,
            TransferTips.TransferTermNetworkOnly,
            TransferTips.TransferTermNetworkOnlyNo);
        look(
            TransferSetting.SIMULATE,
            YesNo.YES,
            5 * 16 + 10,
            TransferTips.TransferTermSimulate,
            TransferTips.TransferTermSimulateYes);
        look(
            TransferSetting.SIMULATE,
            YesNo.NO,
            5 * 16 + 11,
            TransferTips.TransferTermSimulate,
            TransferTips.TransferTermSimulateNo);
        // An action has no value, so it is its own.
        look(
            TransferAction.RESET_FILTERS,
            TransferAction.RESET_FILTERS,
            6,
            TransferTips.TransferTermReset,
            TransferTips.TransferTermResetDesc);
        look(
            TransferAction.COMPONENT_TYPES,
            TransferAction.COMPONENT_TYPES,
            130,
            TransferTips.TransferTermTypes,
            TransferTips.TransferTermTypesDesc);
    }

    private final Enum<?> setting;
    @Nullable
    private TransferTips lockedReason;

    /**
     * @param setting      a {@link TransferSetting} or a {@link TransferAction}
     * @param value        the setting's value, for an action the action itself
     * @param lockedReason why the button does nothing while it is disabled, or null if it is never disabled
     */
    public TransferImgButton(final int x, final int y, final Enum<?> setting, final Enum<?> value,
        @Nullable final TransferTips lockedReason) {
        super(x, y, setting, value);
        this.setting = setting;
        this.lockedReason = lockedReason;
    }

    public TransferImgButton(final int x, final int y, final TransferAction action) {
        this(x, y, action, action, null);
    }

    /**
     * @param reason why the button does nothing while it is disabled
     */
    public void setLockedReason(@Nullable final TransferTips reason) {
        this.lockedReason = reason;
    }

    private static void look(final Enum<?> setting, final Enum<?> value, final int iconIndex, final TransferTips title,
        final TransferTips hint) {
        LOOKS.computeIfAbsent(setting, key -> new HashMap<>())
            .put(value, new Look(iconIndex, title, hint));
    }

    @Nullable
    private Look look() {
        final Map<Enum<?>, Look> byValue = LOOKS.get(this.setting);
        return byValue == null ? null : byValue.get(this.getCurrentValue());
    }

    /** Same drawing as AE2's button, with the icon looked up here. */
    @Override
    public void drawButton(final Minecraft mc, final int mouseX, final int mouseY) {
        if (this.visible) {
            this.field_146123_n = mouseX >= this.xPosition && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.getWidth()
                && mouseY < this.yPosition + this.getHeight();
            if (this.enabled) {
                ScreenColor.setGuiColor();
            } else {
                ScreenColor.setDimmedGuiColor();
            }
            mc.renderEngine.bindTexture(ExtraBlockTextures.GuiTexture("guis/states.png"));
            final Look look = this.look();
            final int iconIndex = look == null ? 256 - 1 : look.iconIndex;
            final int uvY = iconIndex / 16;
            final int uvX = iconIndex - uvY * 16;
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glTranslatef(this.xPosition, this.yPosition, 0.0F);
            if (this.isHalfSize()) GL11.glScalef(0.5f, 0.5f, 0.5f);
            this.drawTexturedModalRect(0, 0, 256 - 16, 256 - 16, 16, 16);
            if (this.enabled) {
                ScreenColor.resetGuiColor();
            }
            this.drawTexturedModalRect(0, 0, uvX * 16, uvY * 16, 16, 16);
            if (this.isHalfSize()) GL11.glScalef(2f, 2f, 2f);
            GL11.glTranslatef(-this.xPosition, -this.yPosition, 0.0F);
            this.mouseDragged(mc, mouseX, mouseY);
        }
        ScreenColor.resetGuiColor();
    }

    /** The tooltip: the setting's name, what its value means and, while disabled, why the button does nothing. */
    @Override
    public String getMessage() {
        final Look look = this.look();
        String message = null;
        if (look != null) {
            final String value = look.hint.getLocal()
                .replace("\\n", "\n");
            @SuppressWarnings("unchecked")
            final List<String> wrapped = Minecraft.getMinecraft().fontRenderer.listFormattedStringToWidth(value, 250);
            message = look.title.getLocal() + '\n' + String.join("\n", wrapped);
        }
        if (this.enabled || this.lockedReason == null) {
            return message;
        }
        final String reason = EnumChatFormatting.GRAY + this.lockedReason.getLocal()
            .replace("\\n", "\n");
        return message == null ? reason : message + "\n" + reason;
    }

    private static final class Look {

        private final int iconIndex;
        private final TransferTips title;
        private final TransferTips hint;

        private Look(final int iconIndex, final TransferTips title, final TransferTips hint) {
            this.iconIndex = iconIndex;
            this.title = title;
            this.hint = hint;
        }
    }
}
