package transferterminal.compat;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import javax.annotation.Nullable;

/** Looks up members that only some versions of Applied Energistics 2 have. */
final class SignatureCheck {

    private SignatureCheck() {}

    /**
     * @return the public method with exactly these parameter types, null if this version of the class lacks it
     */
    @Nullable
    static Method publicMethod(final Class<?> owner, final String name, final Class<?>... parameterTypes) {
        try {
            return owner.getMethod(name, parameterTypes);
        } catch (final NoSuchMethodException | SecurityException | LinkageError e) {
            return null;
        }
    }

    /**
     * @return the field made readable whatever its visibility, null if the class has no such field
     */
    @Nullable
    static Field anyField(final Class<?> owner, final String name) {
        try {
            final Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (final NoSuchFieldException | RuntimeException | LinkageError e) {
            return null;
        }
    }

    /**
     * Calls a method found with {@link #publicMethod}, throwing what it throws as if it had been called directly.
     */
    static Object call(final Method method, @Nullable final Object target, final Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(cause);
        } catch (final IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
