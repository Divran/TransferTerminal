package transferterminal.container;

import java.io.IOException;

import appeng.container.sync.SyncCodec;
import appeng.container.sync.SyncRegistrar;
import appeng.container.sync.handlers.ObjectSyncHandler;
import appeng.util.Platform;
import io.netty.buffer.ByteBuf;
import transferterminal.api.TransferSetting;
import transferterminal.api.TransferSettings;

/**
 * Keeps one {@link TransferSetting} of a terminal in step between the server and an open screen. A value the client
 * sends is written to the terminal's settings.
 */
public final class SettingSync<E extends Enum<E>> {

    private final ObjectSyncHandler<E> handler;
    private final TransferSetting setting;
    private final TransferSettings settings;
    private final Class<E> enumClass;
    private ObjectSyncHandler.ObjectChangeListener<E> serverListener;

    SettingSync(final SyncRegistrar sync, final String key, final TransferSetting setting, final Class<E> enumClass,
        final TransferSettings settings) {
        this.setting = setting;
        this.settings = settings;
        this.enumClass = enumClass;
        this.handler = sync.object(key, new EnumCodec<>(enumClass), this.readCurrentValue());
        this.handler.onServerChange((oldValue, newValue) -> {
            if (newValue != null) {
                this.settings.put(this.setting, newValue);
            }
            if (this.serverListener != null) {
                this.serverListener.onChange(oldValue, newValue);
            }
        });
    }

    public E get() {
        return this.handler.get();
    }

    public void set(final E value) {
        this.handler.set(value);
    }

    /** Takes over the value the terminal currently has. */
    public void syncFromConfig() {
        this.handler.set(this.readCurrentValue());
    }

    /**
     * @param listener told on the server each time the client changes the value
     */
    public void onServerChange(final ObjectSyncHandler.ObjectChangeListener<E> listener) {
        this.serverListener = listener;
    }

    /**
     * @param listener told on the client each time the server changes the value
     */
    public void onClientChange(final ObjectSyncHandler.ObjectChangeListener<E> listener) {
        this.handler.onClientChange(listener);
    }

    /** Moves on to the next value the setting can take, or back to the one before. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void rotate(final boolean backwards) {
        final E current = this.get() != null ? this.get() : this.readCurrentValue();
        this.set(
            (E) Platform.rotateEnum((Enum) current, backwards, (java.util.EnumSet) this.setting.getPossibleValues()));
    }

    private E readCurrentValue() {
        return this.enumClass.cast(this.settings.get(this.setting));
    }

    private static final class EnumCodec<E extends Enum<E>> implements SyncCodec<E> {

        private final E[] enumValues;

        private EnumCodec(final Class<E> enumClass) {
            this.enumValues = enumClass.getEnumConstants();
        }

        @Override
        public void write(final ByteBuf buf, final E value) {
            buf.writeInt(value.ordinal());
        }

        @Override
        public E read(final ByteBuf buf) throws IOException {
            final int ordinal = buf.readInt();
            if (ordinal < 0 || ordinal >= this.enumValues.length) {
                throw new IOException("Invalid ordinal " + ordinal + " for a Transfer Terminal setting.");
            }
            return this.enumValues[ordinal];
        }

        @Override
        public E copy(final E value) {
            return value;
        }

        @Override
        public boolean valuesEqual(final E a, final E b) {
            return a == b;
        }

        @Override
        public String getTypeKey() {
            return this.enumValues.getClass()
                .getComponentType()
                .getName();
        }
    }
}
