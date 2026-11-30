package transferterminal.api;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;

/** The value of every {@link TransferSetting} of one Transfer Terminal. */
public final class TransferSettings {

    private static final String TAG = "transferSettings";

    private final Map<TransferSetting, Enum<?>> values = new EnumMap<>(TransferSetting.class);
    private final Runnable onChange;

    /**
     * @param onChange run each time a setting gets another value
     */
    public TransferSettings(final Runnable onChange) {
        this.onChange = onChange;
        for (final TransferSetting setting : TransferSetting.values()) {
            this.values.put(setting, setting.getDefault());
        }
    }

    public Enum<?> get(final TransferSetting setting) {
        return this.values.get(setting);
    }

    /**
     * Values the setting cannot take are ignored, as they may come from a client.
     */
    public void put(final TransferSetting setting, final Enum<?> value) {
        if (value == null || !setting.getPossibleValues()
            .contains(value)) {
            return;
        }
        if (this.values.put(setting, value) != value) {
            this.onChange.run();
        }
    }

    public void readFromNBT(final NBTTagCompound data) {
        final NBTTagCompound saved = data.getCompoundTag(TAG);
        for (final TransferSetting setting : TransferSetting.values()) {
            Enum<?> loaded = setting.getDefault();
            final String name = saved.getString(setting.name());
            for (final Enum<?> candidate : setting.getPossibleValues()) {
                if (candidate.name()
                    .equals(name)) {
                    loaded = candidate;
                }
            }
            this.values.put(setting, loaded);
        }
    }

    public void writeToNBT(final NBTTagCompound data) {
        final NBTTagCompound saved = new NBTTagCompound();
        for (final Map.Entry<TransferSetting, Enum<?>> entry : this.values.entrySet()) {
            saved.setString(
                entry.getKey()
                    .name(),
                entry.getValue()
                    .name());
        }
        data.setTag(TAG, saved);
    }
}
