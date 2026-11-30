package transferterminal.mixins.late;

import java.util.IdentityHashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import appeng.api.config.Actionable;
import appeng.api.config.SecurityPermissions;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.data.IAEStack;
import appeng.me.cache.SecurityCache;
import appeng.me.storage.NetworkInventoryHandler;
import transferterminal.mixinplugin.TraceHooks;
import transferterminal.trace.InjectTrace;

/**
 * Records where a simulated insert into networked storage puts a stack, see {@link InjectTrace}. Real insertions and
 * simulations nobody traces go through untouched.
 * <p>
 * The five places a network hands the stack to a storage handler are, in the order they appear: the sticky pass, pass
 * 1, pass 2 when the handler already took some in pass 1, pass 2 otherwise, and pass 2 of a real insertion, which is
 * never traced.
 */
@Mixin(value = NetworkInventoryHandler.class, remap = false)
public abstract class MixinNetworkInventoryHandler {

    @Shadow
    @Final
    private SecurityCache security;

    @WrapOperation(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.TEST_PERMISSION),
        require = 0)
    private boolean transferterminal$traceDenied(final NetworkInventoryHandler<?> self, final BaseActionSource src,
        final SecurityPermissions permission, final Operation<Boolean> original,
        @Local(argsOnly = true) final Actionable type) {
        final boolean denied = original.call(self, src, permission);
        if (denied) {
            final InjectTrace trace = InjectTrace.current(type);
            if (trace != null) {
                trace.denied(this.security == null ? null : this.security.getGrid());
            }
        }
        return denied;
    }

    @WrapOperation(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.HAND_OVER, ordinal = 0),
        require = 0)
    private IAEStack<?> transferterminal$traceSticky(final IMEInventoryHandler<?> inv, final IAEStack<?> input,
        final Actionable type, final BaseActionSource src, final Operation<IAEStack<?>> original) {
        final InjectTrace trace = InjectTrace.current(type);
        if (trace == null) {
            return original.call(inv, input, type, src);
        }

        final InjectTrace.Entry entry = trace.begin(inv, inv.getSticky());
        final long before = input.getStackSize();
        final IAEStack<?> after = original.call(inv, input, type, src);
        InjectTrace.finish(entry, before, after);
        return after;
    }

    @WrapOperation(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.HAND_OVER, ordinal = 1),
        require = 0)
    private IAEStack<?> transferterminal$tracePassOne(final IMEInventoryHandler<?> inv, final IAEStack<?> input,
        final Actionable type, final BaseActionSource src, final Operation<IAEStack<?>> original,
        @Share("passOne") final LocalRef<Map<IMEInventoryHandler<?>, InjectTrace.Mark[]>> passOne) {
        final InjectTrace trace = InjectTrace.current(type);
        if (trace == null) {
            return original.call(inv, input, type, src);
        }

        final long before = input.getStackSize();
        final InjectTrace.Entry entry = trace.begin(inv, false);
        final InjectTrace.Mark nestedFrom = trace.mark();
        final IAEStack<?> after = original.call(inv, input, type, src);
        InjectTrace.finish(entry, before, after);

        if (passOne.get() == null) {
            passOne.set(new IdentityHashMap<>());
        }
        passOne.get()
            .put(inv, new InjectTrace.Mark[] { nestedFrom, trace.mark() });
        return after;
    }

    /**
     * Pass 2 hands the handler the stack again together with what it took in pass 1, so whatever a subnetwork behind it
     * recorded in pass 1 is recorded a second time and has to go. What the handler takes on top of pass 1 is the size
     * of
     * the stack still to store, {@code remaining}, less what comes back.
     */
    @WrapOperation(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.HAND_OVER, ordinal = 2),
        require = 0)
    private IAEStack<?> transferterminal$tracePassTwoCombined(final IMEInventoryHandler<?> inv,
        final IAEStack<?> combined, final Actionable type, final BaseActionSource src,
        final Operation<IAEStack<?>> original, @Local(argsOnly = true) final IAEStack<?> remaining,
        @Share("passOne") final LocalRef<Map<IMEInventoryHandler<?>, InjectTrace.Mark[]>> passOne) {
        final InjectTrace trace = InjectTrace.current(type);
        if (trace == null) {
            return original.call(inv, combined, type, src);
        }

        final long before = remaining.getStackSize();
        final InjectTrace.Entry entry = trace.begin(inv, false);
        final InjectTrace.Mark[] nested = passOne.get() == null ? null
            : passOne.get()
                .get(inv);
        if (nested != null) {
            trace.discard(nested[0], nested[1]);
        }

        final IAEStack<?> leftover = original.call(inv, combined, type, src);
        InjectTrace.finish(entry, before, leftover);
        return leftover;
    }

    @WrapOperation(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.HAND_OVER, ordinal = 3),
        require = 0)
    private IAEStack<?> transferterminal$tracePassTwo(final IMEInventoryHandler<?> inv, final IAEStack<?> input,
        final Actionable type, final BaseActionSource src, final Operation<IAEStack<?>> original) {
        final InjectTrace trace = InjectTrace.current(type);
        if (trace == null) {
            return original.call(inv, input, type, src);
        }

        final long before = input.getStackSize();
        final InjectTrace.Entry entry = trace.begin(inv, false);
        final IAEStack<?> after = original.call(inv, input, type, src);
        InjectTrace.finish(entry, before, after);
        return after;
    }
}
