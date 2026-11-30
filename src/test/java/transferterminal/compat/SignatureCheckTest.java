package transferterminal.compat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

import org.junit.Test;

public final class SignatureCheckTest {

    /** Stands in for a version of AE2 that has the newer functions. */
    public static class Newer {

        private static final String HIDDEN = "hidden";

        public String links(final Class<?> type) {
            return "old";
        }

        public String links(final Class<?> type, final boolean both) {
            return "new";
        }

        public static <R> R guard(final Supplier<R> body) {
            return body.get();
        }

        public String fails() {
            throw new IllegalArgumentException("from inside");
        }
    }

    /** Stands in for a version of AE2 that lacks them. */
    public static class Older {

        public String links(final Class<?> type) {
            return "old";
        }
    }

    @Test
    public void findsAMethodOnlyByItsExactParameters() {
        assertNotNull(SignatureCheck.publicMethod(Newer.class, "links", Class.class, boolean.class));
        assertNull(SignatureCheck.publicMethod(Older.class, "links", Class.class, boolean.class));
        assertNull(SignatureCheck.publicMethod(Older.class, "guard", Supplier.class));
    }

    @Test
    public void callsTheMethodItFound() {
        final Method links = SignatureCheck.publicMethod(Newer.class, "links", Class.class, boolean.class);
        assertEquals("new", SignatureCheck.call(links, new Newer(), String.class, true));

        final Method guard = SignatureCheck.publicMethod(Newer.class, "guard", Supplier.class);
        final Supplier<String> body = () -> "ran";
        assertEquals("ran", SignatureCheck.call(guard, null, body));
    }

    @Test
    public void throwsWhatTheMethodThrows() {
        final Method fails = SignatureCheck.publicMethod(Newer.class, "fails");
        try {
            SignatureCheck.call(fails, new Newer());
            fail("expected the method's own exception");
        } catch (final IllegalArgumentException e) {
            assertEquals("from inside", e.getMessage());
        }
    }

    @Test
    public void readsAPrivateFieldAndReportsAMissingOne() throws IllegalAccessException {
        final Field hidden = SignatureCheck.anyField(Newer.class, "HIDDEN");
        assertNotNull(hidden);
        assertEquals("hidden", hidden.get(null));
        assertNull(SignatureCheck.anyField(Older.class, "HIDDEN"));
    }
}
