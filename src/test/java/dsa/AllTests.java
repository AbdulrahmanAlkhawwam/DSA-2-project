package dsa;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Runs every {@code static void test...()} method of the test classes and exits with a
 * non-zero status if any of them fails. Run it from the project root (tests read {@code examples/}).
 */
public final class AllTests {

    private static final Class<?>[] SUITES = {RectTests.class, TreeTests.class};

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;
        for (Class<?> suite : SUITES) {
            for (Method method : suite.getDeclaredMethods()) {
                if (!method.getName().startsWith("test") || !Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                String name = suite.getSimpleName() + "." + method.getName();
                try {
                    method.setAccessible(true);
                    method.invoke(null);
                    passed++;
                    System.out.println("  ok    " + name);
                } catch (InvocationTargetException e) {
                    failed++;
                    System.out.println("  FAIL  " + name + ": " + e.getCause());
                } catch (ReflectiveOperationException e) {
                    failed++;
                    System.out.println("  FAIL  " + name + ": " + e);
                }
            }
        }
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
