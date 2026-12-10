package dsa;

import java.util.Objects;

/** Tiny assertion helpers, so the tests need nothing beyond the JDK. */
final class Check {

    private Check() {
    }

    static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    interface Action {
        void run() throws Exception;
    }

    /** Runs {@code action} and returns the message of the exception it must throw. */
    static String fails(Class<? extends Exception> type, Action action) {
        try {
            action.run();
        } catch (Exception e) {
            if (type.isInstance(e)) {
                return e.getMessage();
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e, e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
