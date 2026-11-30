package transferterminal.api;

import java.util.EnumSet;

import appeng.api.config.YesNo;

/** The filters a Transfer Terminal keeps, with the values each can take. */
public enum TransferSetting {

    DIRECTION(TransferDirection.BOTH, EnumSet.allOf(TransferDirection.class)),
    CRAFTING_CARD_ONLY(YesNo.NO, EnumSet.of(YesNo.YES, YesNo.NO)),
    HIDE_UNFILTERED(YesNo.NO, EnumSet.of(YesNo.YES, YesNo.NO)),
    NETWORK_ONLY(YesNo.NO, EnumSet.of(YesNo.YES, YesNo.NO)),
    SIMULATE(YesNo.NO, EnumSet.of(YesNo.YES, YesNo.NO));

    private final Enum<?> defaultValue;
    private final EnumSet<? extends Enum<?>> possibleValues;

    TransferSetting(final Enum<?> defaultValue, final EnumSet<? extends Enum<?>> possibleValues) {
        this.defaultValue = defaultValue;
        this.possibleValues = possibleValues;
    }

    public Enum<?> getDefault() {
        return this.defaultValue;
    }

    public EnumSet<? extends Enum<?>> getPossibleValues() {
        return this.possibleValues;
    }
}
