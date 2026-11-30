package transferterminal.trace;

import static appeng.util.item.AEItemStackType.ITEM_STACK_TYPE;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IItemList;
import appeng.me.storage.NetworkInventoryHandler;
import appeng.util.item.AEItemStack;

/**
 * Proves on the installed Applied Energistics 2 that a simulated insert is recorded the way the Transfer Terminal
 * expects. The recording is hooked into AE2's storage routing from outside, and those hooks are left out rather than
 * crashing the game when AE2 routes differently. So before trusting them, a small network of made-up storage is asked
 * where it would put a stack, once, and the record is compared with what must come out.
 * <p>
 * Refusals for lack of permission are not covered, as they need a player and a security terminal.
 */
public final class TraceSelfTest {

    private static Boolean passed;

    private TraceSelfTest() {}

    /**
     * Only call once the game has started, as it uses an item.
     */
    public static synchronized boolean passes() {
        if (passed == null) {
            boolean result;
            try {
                result = stickyStorageClaims() && bothPassesCountOnce();
            } catch (final RuntimeException | LinkageError e) {
                result = false;
            }
            passed = result;
        }
        return passed;
    }

    /** A sticky handler takes what it can and shuts everything else out. */
    private static boolean stickyStorageClaims() {
        final NetworkInventoryHandler<IAEItemStack> network = new NetworkInventoryHandler<>(ITEM_STACK_TYPE, null);
        final Probe sticky = new Probe(10, 0, 0, true);
        final Probe other = new Probe(100, 0, 0, false);
        network.addNewStorage(other);
        network.addNewStorage(sticky);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(network, trace, 64);

        final List<InjectTrace.Entry> entries = trace.getEntries();
        return leftover != null && leftover.getStackSize() == 54
            && entries.size() == 1
            && entries.get(0).handler == sticky
            && entries.get(0).stickyClaim
            && entries.get(0)
                .getAccepted() == 10;
    }

    /**
     * Storage that already holds the item is visited by pass 1 and again by pass 2, which hands it the stack together
     * with what it took before. Its space must be counted once, and the rest must reach the next storage.
     */
    private static boolean bothPassesCountOnce() {
        final NetworkInventoryHandler<IAEItemStack> network = new NetworkInventoryHandler<>(ITEM_STACK_TYPE, null);
        final Probe holding = new Probe(15, 5, 1, false);
        final Probe empty = new Probe(100, 0, 0, false);
        network.addNewStorage(holding);
        network.addNewStorage(empty);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(network, trace, 64);

        return leftover == null && trace.getEntries()
            .size() == 3 && acceptedBy(trace, holding) == 10 && acceptedBy(trace, empty) == 54;
    }

    private static IAEItemStack simulate(final NetworkInventoryHandler<IAEItemStack> network, final InjectTrace trace,
        final long amount) {
        final IAEItemStack stack = AEItemStack.create(new ItemStack(Items.iron_ingot));
        stack.setStackSize(amount);
        return InjectTrace.run(trace, () -> network.injectItems(stack, Actionable.SIMULATE, new BaseActionSource()));
    }

    private static long acceptedBy(final InjectTrace trace, final IMEInventoryHandler<?> handler) {
        long total = 0;
        for (final InjectTrace.Entry entry : trace.getEntries()) {
            if (entry.handler == handler) {
                total += entry.getAccepted();
            }
        }
        return total;
    }

    /** Storage with a fixed capacity that never really stores anything. */
    private static final class Probe implements IMEInventoryHandler<IAEItemStack> {

        private final long capacity;
        private final long stored;
        private final int priority;
        private final boolean sticky;

        private Probe(final long capacity, final long stored, final int priority, final boolean sticky) {
            this.priority = priority;
            this.capacity = capacity;
            this.stored = stored;
            this.sticky = sticky;
        }

        @Override
        public IAEItemStack injectItems(final IAEItemStack input, final Actionable type, final BaseActionSource src) {
            final long accepted = Math.min(Math.max(0, this.capacity - this.stored), input.getStackSize());
            if (accepted == input.getStackSize()) {
                return null;
            }
            final IAEItemStack leftover = input.copy();
            leftover.setStackSize(input.getStackSize() - accepted);
            return leftover;
        }

        @Override
        public IAEItemStack extractItems(final IAEItemStack request, final Actionable mode,
            final BaseActionSource src) {
            if (this.stored <= 0) {
                return null;
            }
            final IAEItemStack out = request.copy();
            out.setStackSize(Math.min(this.stored, request.getStackSize()));
            return out;
        }

        @Override
        public IItemList<IAEItemStack> getAvailableItems(final IItemList<IAEItemStack> out, final int iteration) {
            return out;
        }

        @Override
        public IAEStackType<?> getStackType() {
            return ITEM_STACK_TYPE;
        }

        @Override
        public AccessRestriction getAccess() {
            return AccessRestriction.READ_WRITE;
        }

        @Override
        public boolean isPrioritized(final IAEItemStack input) {
            return this.sticky;
        }

        @Override
        public boolean canAccept(final IAEItemStack input) {
            return true;
        }

        @Override
        public int getPriority() {
            return this.priority;
        }

        @Override
        public int getSlot() {
            return 0;
        }

        @Override
        public boolean validForPass(final int i) {
            return true;
        }

        @Override
        public boolean getSticky() {
            return this.sticky;
        }
    }
}
