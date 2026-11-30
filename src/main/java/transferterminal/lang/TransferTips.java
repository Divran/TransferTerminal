package transferterminal.lang;

import appeng.core.localization.Localization;

/** Tooltips of the Transfer Terminal's buttons and of its item. */
public enum TransferTips implements Localization {

    TransferTermDirection,
    TransferTermImport,
    TransferTermExport,
    TransferTermBoth,
    TransferTermCraftingOnly,
    TransferTermCraftingOnlyYes,
    TransferTermCraftingOnlyNo,
    TransferTermHideUnfiltered,
    TransferTermHideUnfilteredYes,
    TransferTermHideUnfilteredNo,
    TransferTermNetworkOnly,
    TransferTermNetworkOnlyYes,
    TransferTermNetworkOnlyNo,
    TransferTermReset,
    TransferTermResetDesc,
    TransferTermTypes,
    TransferTermTypesDesc,
    TransferTermSimulate,
    TransferTermSimulateYes,
    TransferTermSimulateNo,
    TransferTermDirectionLocked,
    TransferTermSimulateNeedsStack,
    TransferTermSimulateUnavailable,
    TransferTermFilterLocked,
    TransferTerminal;

    @Override
    public String getUnlocalized() {
        return "transferterminal.tooltip." + this.name();
    }
}
