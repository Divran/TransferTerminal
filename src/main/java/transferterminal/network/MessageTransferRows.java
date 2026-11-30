package transferterminal.network;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import transferterminal.TransferTerminalMod;
import transferterminal.api.TransferComponentInfo;

/**
 * Sends a window of the Transfer Terminal's rows to the client, split over several messages if it is large.
 */
public final class MessageTransferRows implements IMessage {

    private boolean first;
    private boolean last;
    private int total;
    private int start;

    /** Rows already written with {@link TransferComponentInfo#write}, only set on the sending side. */
    private List<byte[]> written;

    /** Only set on the receiving side. */
    private List<TransferComponentInfo> rows;

    /** Needed by the network channel to build the message it receives. */
    public MessageTransferRows() {}

    /**
     * @param first whether this message starts a new window
     * @param last  whether this message completes the window
     * @param total how many rows the whole result has
     * @param start position of the window's first row in the whole result
     * @param rows  rows already written with {@link TransferComponentInfo#write}
     */
    public MessageTransferRows(final boolean first, final boolean last, final int total, final int start,
        final List<byte[]> rows) {
        this.first = first;
        this.last = last;
        this.total = total;
        this.start = start;
        this.written = rows;
    }

    @Override
    public void toBytes(final ByteBuf buf) {
        buf.writeBoolean(this.first);
        buf.writeBoolean(this.last);
        buf.writeInt(this.total);
        buf.writeInt(this.start);
        buf.writeInt(this.written.size());
        for (final byte[] row : this.written) {
            buf.writeBytes(row);
        }
    }

    @Override
    public void fromBytes(final ByteBuf buf) {
        this.first = buf.readBoolean();
        this.last = buf.readBoolean();
        this.total = buf.readInt();
        this.start = buf.readInt();
        final int count = buf.readInt();
        this.rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            this.rows.add(TransferComponentInfo.read(buf));
        }
    }

    public static final class Handler implements IMessageHandler<MessageTransferRows, IMessage> {

        @Override
        public IMessage onMessage(final MessageTransferRows message, final MessageContext context) {
            TransferTerminalMod.proxy
                .receiveRows(message.rows, message.total, message.start, message.first, message.last);
            return null;
        }
    }
}
