package transferterminal.mixinplugin;

import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import org.spongepowered.asm.lib.tree.AbstractInsnNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.MethodInsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Checks, after the crafting mixin was applied, that its hook really ended up in AE2's code. The hook is optional so
 * that an AE2 with reworked crafting storage still starts; this is how the mod then knows to turn Simulate Insertion
 * off. The storage hooks are placed too late to be seen from here and are checked by {@code TraceSelfTest} instead.
 */
public final class TracePlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(final String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName,
        final IMixinInfo mixinInfo) {}

    @Override
    public void postApply(final String targetClassName, final ClassNode targetClass, final String mixinClassName,
        final IMixinInfo mixinInfo) {
        if (TraceHooks.CRAFTING_CLASS.equals(targetClassName)) {
            TraceHooks.craftingTraced(calls(targetClass, TraceHooks.CRAFTING_HOOK));
        }
    }

    /**
     * @return whether the class's {@code injectItems} calls the hook
     */
    private static boolean calls(final ClassNode targetClass, final String hook) {
        for (final MethodNode method : targetClass.methods) {
            if (!"injectItems".equals(method.name)) {
                continue;
            }
            final ListIterator<AbstractInsnNode> instructions = method.instructions.iterator();
            while (instructions.hasNext()) {
                // The mixin library renames a hook but keeps its own name as the ending.
                if (instructions.next() instanceof MethodInsnNode call && call.name.contains(hook)) {
                    return true;
                }
            }
        }
        return false;
    }
}
