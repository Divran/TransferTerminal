package transferterminal.lang;

import appeng.core.localization.Localization;

/** Text on the Transfer Terminal's screen. */
public enum TransferText implements Localization {

    TransferTerminal,
    TransferTerminalQueryTooltip,
    TransferTerminalSearchTooltip,
    TransferTerminalSearchLanguageWarning,
    TransferTerminalTieTooltip,
    TransferTermIn,
    TransferTermOut,
    TransferTermBoth,
    TransferTermNone,
    TransferTermPriority,
    TransferTermCellTypes,
    TransferTermCards,
    TransferTermSettings,
    TransferTermOreFilter,
    TransferTermFuzzySlot,
    TransferTermShowingSlots,
    TransferTermSubNetwork,
    TransferTermSubNetworkTooltip,
    TransferTermLocation,
    TransferTerminalOrderTooltip,
    TransferTerminalNetworkTooltip,
    TransferTerminalMoveTooltip,
    TransferTermStickySeparator,
    TransferTermStickySeparatorDesc,
    TransferTermWouldReceive,
    TransferTermWouldReceiveNothing,
    TransferTermStickyClaimed,
    TransferTermSlotAmount,
    TransferTermLeftover,
    TransferTermLeftoverShort,
    TransferTermDenied,
    TransferTermDeniedShort,
    TransferTermLocked,
    TransferTermLockedShort,
    TransferTermCraftingCpu,
    TransferTermNoDetails,
    TransferTermQueryAmountHint;

    @Override
    public String getUnlocalized() {
        return "transferterminal.gui." + this.name();
    }
}
