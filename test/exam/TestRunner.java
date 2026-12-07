package exam;

import java.util.ArrayList;
import java.util.List;

public final class TestRunner {
    private final List<String> failed = new ArrayList<>();
    private int passed;

    public void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("OK   " + name);
        } catch (Throwable error) {
            failed.add(name);
            System.out.println("FAIL " + name);
            error.printStackTrace(System.out);
        }
    }

    public int finish() {
        System.out.println();
        System.out.println("Пройдено: " + passed + ", упало: " + failed.size());
        if (!failed.isEmpty()) {
            System.out.println("Упавшие тесты: " + String.join(", ", failed));
            return 1;
        }
        return 0;
    }
}
