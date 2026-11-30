package transferterminal.test;

import static appeng.util.item.AEItemStackType.ITEM_STACK_TYPE;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IItemList;
import appeng.me.storage.NetworkInventoryHandler;
import appeng.util.item.AEItemStack;
import transferterminal.compat.AE2Compat;
import transferterminal.trace.InjectTrace;

public class InjectTraceFunctionalTest {

    private static final BaseActionSource SOURCE = new BaseActionSource();

    /** A network without a security terminal, which a source that is neither a player nor a machine never asks. */
    private static NetworkInventoryHandler<IAEItemStack> network() {
        return new NetworkInventoryHandler<>(ITEM_STACK_TYPE, null);
    }

    private static IAEItemStack iron(final long amount) {
        final IAEItemStack stack = AEItemStack.create(new ItemStack(Items.iron_ingot));
        stack.setStackSize(amount);
        return stack;
    }

    private static IAEItemStack simulate(final NetworkInventoryHandler<IAEItemStack> network, final InjectTrace trace,
        final long amount) {
        return InjectTrace.run(trace, () -> network.injectItems(iron(amount), Actionable.SIMULATE, SOURCE));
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

    @Test
    public void overflowIsRecordedInPriorityOrder() {
        final NetworkInventoryHandler<IAEItemStack> network = network();
        final Storage high = new Storage(20).priority(10);
        final Storage low = new Storage(100);
        network.addNewStorage(low);
        network.addNewStorage(high);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(network, trace, 64);

        assertNull(leftover);
        final List<InjectTrace.Entry> entries = trace.getEntries();
        assertEquals(2, entries.size());
        assertSame(high, entries.get(0).handler);
        assertEquals(
            20,
            entries.get(0)
                .getAccepted());
        assertSame(low, entries.get(1).handler);
        assertEquals(
            44,
            entries.get(1)
                .getAccepted());
        assertTrue(entries.get(0).order < entries.get(1).order);
        assertEquals(0, high.stored, "a simulation must not store anything");
    }

    @Test
    public void passTwoOnlyCountsWhatPassOneDidNotTake() {
        final NetworkInventoryHandler<IAEItemStack> network = network();
        // Already holds iron, so pass 1 visits it, and as it is not whitelisted pass 2 visits it again.
        final Storage holding = new Storage(15).holding(5);
        final Storage empty = new Storage(100);
        network.addNewStorage(holding);
        network.addNewStorage(empty);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(network, trace, 64);

        assertNull(leftover);
        assertEquals(10, acceptedBy(trace, holding), "the same space must not be counted twice");
        assertEquals(54, acceptedBy(trace, empty));
    }

    @Test
    public void subnetworkHandlersAreRecordedInsideTheOuterOne() {
        final NetworkInventoryHandler<IAEItemStack> outer = network();
        final NetworkInventoryHandler<IAEItemStack> inner = network();
        final Storage first = new Storage(30);
        final Storage second = new Storage(30).priority(-1);
        inner.addNewStorage(first);
        inner.addNewStorage(second);
        outer.addNewStorage(inner);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(outer, trace, 64);

        assertNotNull(leftover);
        assertEquals(4, leftover.getStackSize());
        assertEquals(60, acceptedBy(trace, inner));
        assertEquals(30, acceptedBy(trace, first));
        assertEquals(30, acceptedBy(trace, second));

        final InjectTrace.Entry outerEntry = trace.getEntries()
            .get(0);
        assertSame(inner, outerEntry.handler);
        for (final InjectTrace.Entry entry : trace.getEntries()
            .subList(
                1,
                trace.getEntries()
                    .size())) {
            assertTrue(entry.order > outerEntry.order);
        }
    }

    @Test
    public void subnetworkVisitedByBothPassesIsCountedOnce() {
        final NetworkInventoryHandler<IAEItemStack> outer = network();
        final NetworkInventoryHandler<IAEItemStack> inner = network();
        // Already holds iron, so the inner network can give some up and pass 1 of the outer network visits it.
        // Pass 2 then hands it the whole stack again, and the inner network routes it a second time.
        final Storage storage = new Storage(15).holding(5);
        inner.addNewStorage(storage);
        outer.addNewStorage(inner);

        final InjectTrace trace = new InjectTrace();
        final IAEItemStack leftover = simulate(outer, trace, 64);

        assertNotNull(leftover);
        assertEquals(54, leftover.getStackSize());
        assertEquals(10, acceptedBy(trace, inner));
        assertEquals(10, acceptedBy(trace, storage), "the subnetwork's storage must not be counted for each pass");
    }

    @Test
    public void aSimulationThatThrowsLeavesTheNetworkUsable() {
        final NetworkInventoryHandler<IAEItemStack> network = network();
        final Storage storage = new Storage(100).failing();
        network.addNewStorage(storage);

        assertThrows(
            IllegalStateException.class,
            () -> AE2Compat.guardSimulation(() -> simulate(network, new InjectTrace(), 64)));

        storage.failing = false;
        assertNull(
            simulate(network, new InjectTrace(), 64),
            "the network must not still count itself as busy with the simulation that threw");
    }

    @Test
    public void realInsertionsAreNotRecorded() {
        final NetworkInventoryHandler<IAEItemStack> network = network();
        final Storage storage = new Storage(100);
        network.addNewStorage(storage);

        final InjectTrace trace = new InjectTrace();
        InjectTrace.run(trace, () -> network.injectItems(iron(64), Actionable.MODULATE, SOURCE));

        assertTrue(
            trace.getEntries()
                .isEmpty());
        assertEquals(64, storage.stored);
    }

    @Test
    public void traceEndsWithRun() {
        final InjectTrace trace = new InjectTrace();
        InjectTrace.run(trace, () -> {
            assertSame(trace, InjectTrace.current(Actionable.SIMULATE));
            assertNull(InjectTrace.current(Actionable.MODULATE));
            return null;
        });
        assertNull(InjectTrace.current(Actionable.SIMULATE));
    }

    /** Storage for iron with a fixed capacity. */
    private static final class Storage implements IMEInventoryHandler<IAEItemStack> {

        private final long capacity;
        private long stored;
        private int priority;
        private boolean failing;

        private Storage(final long capacity) {
            this.capacity = capacity;
        }

        private Storage priority(final int value) {
            this.priority = value;
            return this;
        }

        private Storage holding(final long amount) {
            this.stored = amount;
            return this;
        }

        /** Throws on every insert, like broken storage from another mod. */
        private Storage failing() {
            this.failing = true;
            return this;
        }

        @Override
        public IAEItemStack injectItems(final IAEItemStack input, final Actionable type, final BaseActionSource src) {
            if (this.failing) {
                throw new IllegalStateException("broken storage");
            }
            final long accepted = Math.min(Math.max(0, this.capacity - this.stored), input.getStackSize());
            if (type == Actionable.MODULATE) {
                this.stored += accepted;
            }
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
            return false;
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
            return false;
        }
    }
}
