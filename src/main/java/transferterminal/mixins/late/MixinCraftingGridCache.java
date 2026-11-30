package transferterminal.mixins.late;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.data.IAEStack;
import appeng.me.cache.CraftingGridCache;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import transferterminal.mixinplugin.TraceHooks;
import transferterminal.trace.InjectTrace;

/** Records the part of a simulated insert that a crafting CPU waiting for the stack would take. */
@Mixin(value = CraftingGridCache.class, remap = false)
public abstract class MixinCraftingGridCache {

    @Shadow
    @Final
    protected IGrid grid;

    @Redirect(
        method = TraceHooks.INJECT_ITEMS,
        at = @At(value = "INVOKE", target = TraceHooks.CPU_HAND_OVER),
        require = 0)
    private IAEStack<?> transferterminal$traceCpu(final CraftingCPUCluster cpu, final IAEStack<?> input,
        final Actionable type, final BaseActionSource src) {
        final InjectTrace trace = InjectTrace.current(type);
        if (trace == null) {
            return cpu.injectItems(input, type, src);
        }

        final long before = input.getStackSize();
        final IAEStack<?> after = cpu.injectItems(input, type, src);
        trace.cpu(cpu, this.grid, before, after);
        return after;
    }
}
