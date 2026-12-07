package exam;

import java.util.Objects;

public final class TestAssert {
    private TestAssert() {
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    message + ": ожидалось <" + expected + ">, получено <" + actual + ">"
            );
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertThrows(Class<? extends Throwable> expected, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError(
                    message + ": ожидалось " + expected.getSimpleName()
                            + ", получено " + actual.getClass().getSimpleName(),
                    actual
            );
        }

        throw new AssertionError(
                message + ": ожидалось исключение " + expected.getSimpleName() + ", но его не было"
        );
    }
}
